package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

object MediaCodecUtil {

    fun decodeDataUri(dataUri: String): ImageBitmap? {
        if (dataUri.isBlank()) return null
        return runCatching {
            val base64Part = dataUri.substringAfter("base64,", dataUri)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    fun compressImageToDataUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 900,
        quality: Int = 78,
        maxBytes: Int = 480_000,
    ): String? {
        return runCatching {
            val bitmap = decodeScaledBitmap(context, uri, maxDimension) ?: return null
            val out = compressBitmapToJpegBytes(bitmap, quality, maxBytes)
            bitmap.recycle()
            "data:image/jpeg;base64," + Base64.encodeToString(out, Base64.NO_WRAP)
        }.getOrNull()
    }

    /**
     * Compresses a user-selected gallery wallpaper to a Firestore-safe data URI
     * and extracts a contrast-safe vibrant two-tone hex gradient for message bubbles.
     */
    fun compressWallpaperWithPalette(
        context: Context,
        uri: Uri,
    ): Triple<String, String, String>? {
        return runCatching {
            val bitmap = decodeScaledBitmap(context, uri, 960) ?: return null
            val (startHex, endHex) = extractBubbleGradientHexes(bitmap)
            val bytes = compressBitmapToJpegBytes(bitmap, initialQuality = 76, maxBytes = 420_000)
            bitmap.recycle()
            val dataUri = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            Triple(dataUri, startHex, endHex)
        }.getOrNull()
    }

    fun extractBubbleGradientHexes(source: Bitmap): Pair<String, String> {
        val sample = Bitmap.createScaledBitmap(source, 36, 36, true)
        val hueBuckets = IntArray(12)
        val bucketBestColor = IntArray(12)
        val bucketBestScore = FloatArray(12) { -1f }
        val hsv = FloatArray(3)

        for (y in 0 until sample.height) {
            for (x in 0 until sample.width) {
                val px = sample.getPixel(x, y)
                Color.colorToHSV(px, hsv)
                val sat = hsv[1]
                val value = hsv[2]
                if (value < 0.14f || value > 0.96f) continue
                val bucket = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
                val score = sat * 1.4f + (1f - kotlin.math.abs(value - 0.52f))
                hueBuckets[bucket]++
                if (score > bucketBestScore[bucket]) {
                    bucketBestScore[bucket] = score
                    bucketBestColor[bucket] = px
                }
            }
        }
        sample.recycle()

        val ranked = (0 until 12)
            .filter { hueBuckets[it] > 0 }
            .sortedByDescending { hueBuckets[it] * (0.6f + bucketBestScore[it]) }

        if (ranked.isEmpty()) return "#7C3AED" to "#2563EB"

        val primaryColor = clampForWhiteTextContrast(bucketBestColor[ranked.first()])
        val secondaryBucket = ranked.drop(1).firstOrNull { b ->
            val diff = kotlin.math.abs(b - ranked.first())
            min(diff, 12 - diff) >= 2
        }
        val secondaryColor = if (secondaryBucket != null) {
            clampForWhiteTextContrast(bucketBestColor[secondaryBucket])
        } else {
            shiftHueForPair(primaryColor)
        }
        return toHex(primaryColor) to toHex(secondaryColor)
    }

    private fun clampForWhiteTextContrast(color: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[1] = hsv[1].coerceIn(0.45f, 0.88f)
        hsv[2] = hsv[2].coerceIn(0.32f, 0.68f)
        return Color.HSVToColor(hsv)
    }

    private fun shiftHueForPair(color: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + 38f) % 360f
        hsv[1] = hsv[1].coerceIn(0.50f, 0.90f)
        hsv[2] = hsv[2].coerceIn(0.34f, 0.66f)
        return Color.HSVToColor(hsv)
    }

    private fun toHex(color: Int): String = String.format("#%06X", 0xFFFFFF and color)

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val largest = max(bounds.outWidth, bounds.outHeight)
        var inSampleSize = 1
        while (largest / inSampleSize > maxDim * 2) {
            inSampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val ratio = min(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height)
        if (ratio >= 1f) return decoded
        val scaled = Bitmap.createScaledBitmap(
            decoded,
            max(1, (decoded.width * ratio).toInt()),
            max(1, (decoded.height * ratio).toInt()),
            true,
        )
        if (scaled != decoded) decoded.recycle()
        return scaled
    }

    private fun compressBitmapToJpegBytes(
        bitmap: Bitmap,
        initialQuality: Int,
        maxBytes: Int,
    ): ByteArray {
        var quality = initialQuality
        val baos = ByteArrayOutputStream()
        do {
            baos.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            quality -= 10
        } while (baos.size() > maxBytes && quality >= 30)
        return baos.toByteArray()
    }
}
