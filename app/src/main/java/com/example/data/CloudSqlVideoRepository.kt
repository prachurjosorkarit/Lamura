package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

data class UploadedVideoResult(
    val playbackUri: String,
    val videoId: String,
    val backendUsed: String,
    val sizeBytes: Long,
)

/**
 * Dual-mode Cloud Video Storage repository for Lumora:
 * 1. If `R.string.cloud_sql_video_api_base_url` is configured (HTTPS endpoint backed by Cloud SQL),
 *    uploads video binaries via authenticated OkHttp multipart POST (`Authorization: Bearer <Firebase ID Token>`).
 * 2. Out-of-the-box cloud sync: uploads chunked video payloads (up to 6 MB per clip) to Cloud Firestore
 *    `/videoAssets/{videoId}/chunks/{chunkIndex}` and caches the `.mp4` locally for instant ExoPlayer playback
 *    across all devices.
 */
class CloudSqlVideoRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
) {
    private val videoCacheDir: File by lazy {
        File(context.cacheDir, "lumora_videos").apply { mkdirs() }
    }

    private val staticBaseUrl: String by lazy {
        runCatching { context.getString(R.string.cloud_sql_video_api_base_url).trim() }
            .getOrDefault("")
            .trimEnd('/')
    }

    @Volatile
    private var dynamicBaseUrl: String = ""

    fun updateCloudSqlEndpoint(url: String) {
        dynamicBaseUrl = url.trim().trimEnd('/')
    }

    val activeCloudSqlBaseUrl: String
        get() = dynamicBaseUrl.ifBlank { staticBaseUrl }

    val isCloudSqlApiConfigured: Boolean
        get() = activeCloudSqlBaseUrl.startsWith("https://")

    val storageBackendLabel: String
        get() = if (isCloudSqlApiConfigured) "Cloud SQL API Active" else "BanglaTok Cloud Sync (Cloud SQL Ready)"

    suspend fun testCloudSqlConnection(endpointUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val clean = endpointUrl.trim().trimEnd('/')
        if (!clean.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Endpoint must start with https://"))
        }
        try {
            val req = Request.Builder().url("$clean/health").get().build()
            httpClient.newCall(req).execute().use { res ->
                if (res.isSuccessful) Result.success("Cloud SQL API Connected (HTTP ${res.code})")
                else Result.failure(IllegalStateException("Endpoint responded with HTTP ${res.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    suspend fun uploadVideo(
        sourceUri: Uri,
        ownerId: String,
    ): Result<UploadedVideoResult> = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(sourceUri)
                ?.takeIf { it.startsWith("video/") }
                ?: "video/mp4"

            val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                input.readBytes()
            } ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected video file."))

            if (rawBytes.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Selected video file is empty."))
            }

            // Path 1: Authenticated Cloud SQL REST API (when base URL is configured)
            if (isCloudSqlApiConfigured) {
                val idToken = Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
                if (!idToken.isNullOrBlank()) {
                    val body = MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart(
                            "video",
                            "lumora_${System.currentTimeMillis()}.mp4",
                            rawBytes.toRequestBody(mimeType.toMediaTypeOrNull()),
                        )
                        .addFormDataPart("owner_id", ownerId)
                        .addFormDataPart("mime_type", mimeType)
                        .build()

                    val request = Request.Builder()
                        .url("$activeCloudSqlBaseUrl/api/videos/upload")
                        .header("Authorization", "Bearer $idToken")
                        .post(body)
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val responseBody = response.body?.string().orEmpty()
                        if (response.isSuccessful && responseBody.isNotBlank()) {
                            val json = JSONObject(responseBody)
                            val streamUrl = json.optString("streamUrl")
                            val videoId = json.optString("videoId").ifBlank { UUID.randomUUID().toString() }
                            if (streamUrl.isNotBlank()) {
                                return@withContext Result.success(
                                    UploadedVideoResult(
                                        playbackUri = streamUrl,
                                        videoId = videoId,
                                        backendUsed = "Cloud SQL",
                                        sizeBytes = rawBytes.size.toLong(),
                                    ),
                                )
                            }
                        } else {
                            Log.w(
                                "CloudSqlVideoRepo",
                                "Cloud SQL API upload returned HTTP ${response.code}, falling back to built-in Cloud Video Sync.",
                            )
                        }
                    }
                }
            }

            // Path 2: Out-of-the-box Cloud Firestore Chunked Video Storage (up to 6 MB per clip)
            val maxBytes = 6 * 1024 * 1024
            if (rawBytes.size > maxBytes) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        "Video is ${(rawBytes.size / (1024 * 1024))} MB. Trim under 6 MB for built-in cloud sync, or configure your Cloud SQL API URL for large videos.",
                    ),
                )
            }

            val videoId = "vid_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val chunkSizeBytes = 420 * 1024 // ~560 KB Base64 safely under 1 MB Firestore doc cap
            val totalChunks = (rawBytes.size + chunkSizeBytes - 1) / chunkSizeBytes

            // Cache immediately on uploader's device for zero-latency playback
            val cachedFile = File(videoCacheDir, "$videoId.mp4")
            cachedFile.writeBytes(rawBytes)

            val metaDoc = mapOf(
                "ownerId" to ownerId,
                "mimeType" to mimeType,
                "sizeBytes" to rawBytes.size.toLong(),
                "chunkCount" to totalChunks,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection("videoAssets").document(videoId).set(metaDoc).await()

            for (index in 0 until totalChunks) {
                val start = index * chunkSizeBytes
                val end = minOf(start + chunkSizeBytes, rawBytes.size)
                val slice = rawBytes.copyOfRange(start, end)
                val b64 = Base64.encodeToString(slice, Base64.NO_WRAP)
                val chunkDoc = mapOf(
                    "ownerId" to ownerId,
                    "chunkIndex" to index,
                    "data" to b64,
                )
                db.collection("videoAssets")
                    .document(videoId)
                    .collection("chunks")
                    .document(index.toString().padStart(4, '0'))
                    .set(chunkDoc)
                    .await()
            }

            Result.success(
                UploadedVideoResult(
                    playbackUri = "lumora-video://$videoId",
                    videoId = videoId,
                    backendUsed = "Cloud Video Sync",
                    sizeBytes = rawBytes.size.toLong(),
                ),
            )
        } catch (e: Exception) {
            Log.e("CloudSqlVideoRepo", "Video upload failed", e)
            Result.failure(e)
        }
    }

    /**
     * Resolves a stored playback URI (`https://...`, `lumora-video://<id>`, or `content://...`)
     * into a locally playable Uri for Media3 ExoPlayer, downloading & caching cloud chunks if needed.
     */
    suspend fun resolvePlayableVideoUri(mediaUrl: String): Uri? = withContext(Dispatchers.IO) {
        if (mediaUrl.isBlank()) return@withContext null
        if (mediaUrl.startsWith("http://") || mediaUrl.startsWith("https://") || mediaUrl.startsWith("content://") || mediaUrl.startsWith("file://")) {
            return@withContext Uri.parse(mediaUrl)
        }
        if (!mediaUrl.startsWith("lumora-video://")) return@withContext null

        val videoId = mediaUrl.removePrefix("lumora-video://").trim()
        if (videoId.isBlank()) return@withContext null

        val cachedFile = File(videoCacheDir, "$videoId.mp4")
        if (cachedFile.exists() && cachedFile.length() > 0L) {
            return@withContext Uri.fromFile(cachedFile)
        }

        try {
            val chunksSnap = db.collection("videoAssets")
                .document(videoId)
                .collection("chunks")
                .orderBy("chunkIndex", Query.Direction.ASCENDING)
                .get()
                .await()

            if (chunksSnap.isEmpty) return@withContext null

            val tempFile = File(videoCacheDir, "$videoId.tmp")
            tempFile.outputStream().use { out ->
                for (doc in chunksSnap.documents) {
                    val b64 = doc.getString("data") ?: continue
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    out.write(bytes)
                }
            }
            if (tempFile.renameTo(cachedFile)) {
                Uri.fromFile(cachedFile)
            } else {
                Uri.fromFile(tempFile)
            }
        } catch (e: Exception) {
            Log.e("CloudSqlVideoRepo", "Failed to download cloud video $videoId", e)
            null
        }
    }
}
