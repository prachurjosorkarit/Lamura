package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.LumoraFilterPreset
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

object MediaCodecUtil {
    private val bitmapCache = LruCache<Int, ImageBitmap>(48)

    fun compressUriToDataUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 720,
        quality: Int = 68,
    ): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > maxDimension * 2) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null
            val scaled = scaleBitmap(decoded, maxDimension)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val bytes = baos.toByteArray()
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun compressBitmapToDataUri(
        bitmap: Bitmap,
        maxDimension: Int = 720,
        quality: Int = 68,
    ): String {
        val scaled = scaleBitmap(bitmap, maxDimension)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        val bytes = baos.toByteArray()
        if (scaled !== bitmap) scaled.recycle()
        return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun scaleBitmap(src: Bitmap, maxDimension: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDimension && h <= maxDimension) return src
        val ratio = min(maxDimension.toFloat() / w, maxDimension.toFloat() / h)
        return Bitmap.createScaledBitmap(
            src,
            max(1, (w * ratio).toInt()),
            max(1, (h * ratio).toInt()),
            true,
        )
    }

    fun decodeDataUri(dataUri: String): ImageBitmap? {
        if (!dataUri.startsWith("data:image/")) return null
        val key = dataUri.hashCode()
        bitmapCache.get(key)?.let { return it }
        return try {
            val comma = dataUri.indexOf(',')
            if (comma < 0) return null
            val bytes = Base64.decode(dataUri.substring(comma + 1), Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val img = bmp.asImageBitmap()
            bitmapCache.put(key, img)
            img
        } catch (_: Exception) {
            null
        }
    }

    fun buildColorFilter(
        presetName: String,
        brightness: Float = 0f,
        contrast: Float = 1f,
        saturation: Float = 1f,
        warmth: Float = 0f,
    ): ColorFilter? {
        val preset = LumoraFilterPreset.entries.firstOrNull {
            it.label.equals(presetName, ignoreCase = true) || it.name.equals(presetName, ignoreCase = true)
        } ?: LumoraFilterPreset.NORMAL

        val isDefault = preset == LumoraFilterPreset.NORMAL &&
            brightness == 0f && contrast == 1f && saturation == 1f && warmth == 0f
        if (isDefault) return null

        val matrix = ColorMatrix()
        when (preset) {
            LumoraFilterPreset.NORMAL -> {}
            LumoraFilterPreset.CLARENDON -> {
                matrix.setToSaturation(1.25f)
                matrix.timesAssign(contrastMatrix(1.15f, 4f))
            }
            LumoraFilterPreset.GINGHAM -> {
                matrix.setToSaturation(0.75f)
                matrix.timesAssign(contrastMatrix(0.95f, 12f))
            }
            LumoraFilterPreset.MOON -> {
                matrix.setToSaturation(0f)
                matrix.timesAssign(contrastMatrix(1.22f, 6f))
            }
            LumoraFilterPreset.LARK -> {
                matrix.setToSaturation(1.12f)
                matrix.timesAssign(contrastMatrix(1.04f, 14f))
            }
            LumoraFilterPreset.REYES -> {
                matrix.setToSaturation(0.82f)
                matrix.timesAssign(warmthMatrix(0.18f))
            }
            LumoraFilterPreset.JUNO -> {
                matrix.setToSaturation(1.32f)
                matrix.timesAssign(warmthMatrix(0.12f))
            }
            LumoraFilterPreset.SLUMBER -> {
                matrix.setToSaturation(0.68f)
                matrix.timesAssign(warmthMatrix(0.14f))
            }
            LumoraFilterPreset.ADEN -> {
                matrix.setToSaturation(0.86f)
                matrix.timesAssign(contrastMatrix(0.92f, 10f))
            }
        }

        if (saturation != 1f) {
            val sat = ColorMatrix().apply { setToSaturation(saturation.coerceIn(0f, 2f)) }
            matrix.timesAssign(sat)
        }
        if (contrast != 1f || brightness != 0f) {
            matrix.timesAssign(contrastMatrix(contrast.coerceIn(0.5f, 1.8f), brightness * 60f))
        }
        if (warmth != 0f) {
            matrix.timesAssign(warmthMatrix(warmth))
        }
        return ColorFilter.colorMatrix(matrix)
    }

    private fun contrastMatrix(contrast: Float, translate: Float): ColorMatrix {
        val offset = (-.5f * contrast + .5f) * 255f + translate
        return ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, offset,
                0f, contrast, 0f, 0f, offset,
                0f, 0f, contrast, 0f, offset,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
    }

    private fun warmthMatrix(warmth: Float): ColorMatrix {
        val r = (1f + warmth * 0.25f).coerceIn(0.7f, 1.35f)
        val b = (1f - warmth * 0.25f).coerceIn(0.65f, 1.35f)
        return ColorMatrix(
            floatArrayOf(
                r, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, b, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
    }
}
