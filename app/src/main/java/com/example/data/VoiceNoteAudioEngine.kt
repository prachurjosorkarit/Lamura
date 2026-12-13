package com.example.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import android.util.Log
import java.io.File

private const val VOICE_TAG = "MessengerVoiceEngine"

class VoiceNoteAudioEngine(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var startTimeMs: Long = 0L

    private var player: MediaPlayer? = null
    private var currentlyPlayingId: String? = null

    fun startRecording(): Boolean {
        stopRecordingAndDiscard()
        return try {
            val outFile = File(context.cacheDir, "ps_voice_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(32_000)
            mr.setAudioSamplingRate(16_000)
            mr.setMaxDuration(45_000)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            recordingFile = outFile
            startTimeMs = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Could not start voice recording", e)
            stopRecordingAndDiscard()
            false
        }
    }

    /**
     * Stops recording and returns Pair(dataUri, durationSeconds), or null if failed/too short.
     */
    fun stopRecordingAndEncode(): Pair<String, Int>? {
        val mr = recorder ?: return null
        val file = recordingFile
        val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt().coerceIn(1, 60)
        recorder = null
        recordingFile = null

        return try {
            mr.stop()
            mr.release()
            if (file == null || !file.exists() || file.length() <= 0L) return null
            val bytes = file.readBytes()
            file.delete()
            if (bytes.size > 480_000) {
                Log.w(VOICE_TAG, "Voice clip exceeded 480KB limit (${bytes.size} bytes)")
                return null
            }
            val dataUri = "data:audio/mp4;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            dataUri to elapsedSec
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Voice stop/encode error", e)
            runCatching { mr.release() }
            runCatching { file?.delete() }
            null
        }
    }

    fun stopRecordingAndDiscard() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        runCatching { recordingFile?.delete() }
        recordingFile = null
    }

    fun togglePlayback(messageId: String, dataUri: String, onFinished: () -> Unit): Boolean {
        if (currentlyPlayingId == messageId) {
            stopPlayback()
            return false
        }
        stopPlayback()
        if (dataUri.isBlank()) return false
        return try {
            val base64 = dataUri.substringAfter("base64,", dataUri)
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "ps_play_${messageId.take(12)}.m4a")
            tempFile.writeBytes(bytes)
            val mp = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                    runCatching { tempFile.delete() }
                    onFinished()
                }
                prepare()
                start()
            }
            player = mp
            currentlyPlayingId = messageId
            true
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Voice playback error", e)
            stopPlayback()
            false
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentlyPlayingId = null
    }

    fun release() {
        stopRecordingAndDiscard()
        stopPlayback()
    }
}
