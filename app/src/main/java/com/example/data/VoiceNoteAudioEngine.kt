package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Real on-device AAC (.m4a) voice note recorder for Lumora Messenger.
 * Produces compact 24kbps mono audio encoded as a data URI (~3.5 KB/sec) so recordings
 * sync cleanly through Firestore within document size limits and play on any Android device.
 */
class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    fun start(): Result<Unit> {
        cancel()
        return try {
            val file = File(context.cacheDir, "lumora_voice_${System.currentTimeMillis()}.m4a")
            @Suppress("DEPRECATION")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioChannels(1)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(24000)
                setMaxDuration(45_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            outputFile = file
            startedAtMs = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w("VoiceRecorder", "Failed to start MediaRecorder: ${e.message}")
            cancel()
            Result.failure(e)
        }
    }

    /** Returns normalized live microphone amplitude in [0.15f, 1.0f] for waveform bars. */
    fun pollAmplitude(): Float {
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp / 18000f).coerceIn(0.15f, 1f)
        } catch (_: Exception) {
            0.2f
        }
    }

    /** Stops recording, encodes audio to Base64 data URI, and cleans up temp file. */
    suspend fun stopAndEncode(): Result<Pair<String, Long>> = withContext(Dispatchers.IO) {
        val elapsedSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).coerceIn(1L, 45L)
        val file = outputFile
        try {
            recorder?.run {
                try {
                    stop()
                } catch (_: Exception) {
                }
                release()
            }
            recorder = null
            outputFile = null

            if (file == null || !file.exists() || file.length() <= 0L) {
                return@withContext Result.failure(IllegalStateException("Recording too short"))
            }
            val bytes = file.readBytes()
            file.delete()

            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val dataUri = "data:audio/mp4;base64,$base64"
            if (dataUri.length > 600_000) {
                return@withContext Result.failure(IllegalStateException("Voice note exceeded max size"))
            }
            Result.success(dataUri to elapsedSec)
        } catch (e: Exception) {
            file?.delete()
            Result.failure(e)
        }
    }

    fun cancel() {
        try {
            recorder?.run {
                try {
                    stop()
                } catch (_: Exception) {
                }
                release()
            }
        } catch (_: Exception) {
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
    }
}

/**
 * Single-active real MediaPlayer controller for chat voice notes with live playback progress.
 */
class VoiceNotePlayer(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var tempFile: File? = null

    private val _playingMessageId = MutableStateFlow<String?>(null)
    val playingMessageId: StateFlow<String?> = _playingMessageId.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    fun togglePlay(messageId: String, mediaData: String, durationSec: Long) {
        if (_playingMessageId.value == messageId) {
            stop()
            return
        }
        stop()

        val hasRealAudio = mediaData.startsWith("data:audio/") && mediaData.contains("base64,")
        if (!hasRealAudio) {
            // Graceful fallback for older voice messages created before real AAC capture
            _playingMessageId.value = messageId
            _progress.value = 0f
            val totalMs = durationSec.coerceAtLeast(2L) * 1000L
            progressJob = scope.launch {
                val start = System.currentTimeMillis()
                while (isActive) {
                    val ratio = ((System.currentTimeMillis() - start).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                    _progress.value = ratio
                    if (ratio >= 1f) break
                    delay(80)
                }
                stop()
            }
            return
        }

        scope.launch {
            val decodedFile = withContext(Dispatchers.IO) {
                try {
                    val b64 = mediaData.substringAfter("base64,")
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val out = File(context.cacheDir, "lumora_play_${messageId.take(18)}.m4a")
                    out.writeBytes(bytes)
                    out
                } catch (e: Exception) {
                    Log.w("VoicePlayer", "Failed to decode voice note: ${e.message}")
                    null
                }
            } ?: return@launch

            try {
                tempFile = decodedFile
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                    setDataSource(decodedFile.absolutePath)
                    setOnCompletionListener { stop() }
                    setOnErrorListener { _, _, _ ->
                        stop()
                        true
                    }
                    prepare()
                    start()
                }
                mediaPlayer = mp
                _playingMessageId.value = messageId
                _progress.value = 0f

                progressJob = scope.launch {
                    while (isActive && mediaPlayer == mp) {
                        try {
                            if (mp.isPlaying && mp.duration > 0) {
                                _progress.value = (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
                            }
                        } catch (_: Exception) {
                            break
                        }
                        delay(80)
                    }
                }
            } catch (e: Exception) {
                Log.w("VoicePlayer", "MediaPlayer error: ${e.message}")
                stop()
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.run {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
        tempFile?.delete()
        tempFile = null
        _playingMessageId.value = null
        _progress.value = 0f
    }
}
