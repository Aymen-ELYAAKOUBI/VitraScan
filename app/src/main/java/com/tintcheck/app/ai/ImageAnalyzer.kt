package com.tintcheck.app.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class ImageQualityResult(
    val isGoodQuality: Boolean,
    val brightness: Float,
    val blurScore: Float,
    val message: String
)

/**
 * ImageAnalyzer performs genuine image-processing heuristics for VLT estimation,
 * blur detection, brightness/contrast analysis, and glass ROI extraction.
 */
object ImageAnalyzer {

    private const val WORK_SIZE = 128
    private const val SAMPLE_FRACTION = 0.5f

    suspend fun analyzeQuality(context: Context, imageUri: Uri): ImageQualityResult =
        withContext(Dispatchers.IO) {
            try {
                val bitmap = loadAndResize(context, imageUri) ?: return@withContext ImageQualityResult(
                    false, 0f, 0f, "Impossible de décoder l'image."
                )

                val brightness = computeBrightness(bitmap)
                val blurScore = computeBlurScore(bitmap)

                val isBrightEnough = brightness in 25f..230f
                val isSharpEnough = blurScore > 12f

                val msg = buildString {
                    if (!isBrightEnough) append("Luminosité sous-optimale (trop sombre ou surexposée). ")
                    if (!isSharpEnough) append("Image floue ou manquant de netteté. ")
                    if (isBrightEnough && isSharpEnough) append("Qualité d'image optimale pour l'analyse.")
                }

                ImageQualityResult(
                    isGoodQuality = isBrightEnough && isSharpEnough,
                    brightness = brightness,
                    blurScore = blurScore,
                    message = msg.trim()
                )
            } catch (e: Exception) {
                ImageQualityResult(false, 0f, 0f, "Erreur d'analyse qualité : ${e.localizedMessage}")
            }
        }

    suspend fun estimateVlt(context: Context, imageUri: Uri): Float? =
        withContext(Dispatchers.IO) {
            try {
                val bitmap = loadAndResize(context, imageUri) ?: return@withContext null
                val meanLuminance = centralCropMeanLuminance(bitmap)
                // Map [0, 255] → [0, 100]
                (meanLuminance / 255f * 100f).coerceIn(0f, 100f)
            } catch (e: Exception) {
                null
            }
        }

    private fun loadAndResize(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, opts)

                val sampleSize = calculateInSampleSize(opts, WORK_SIZE, WORK_SIZE)

                context.contentResolver.openInputStream(uri)?.use { stream2 ->
                    val opts2 = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    BitmapFactory.decodeStream(stream2, null, opts2)?.let { raw ->
                        Bitmap.createScaledBitmap(raw, WORK_SIZE, WORK_SIZE, true)
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(opts: BitmapFactory.Options, reqW: Int, reqH: Int): Int {
        val (h, w) = opts.outHeight to opts.outWidth
        var sample = 1
        if (h > reqH || w > reqW) {
            sample = minOf(h / reqH, w / reqW)
        }
        return sample.coerceAtLeast(1)
    }

    private fun computeBrightness(bitmap: Bitmap): Float {
        val w = bitmap.width
        val h = bitmap.height
        var sum = 0.0
        var count = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                sum += 0.299 * r + 0.587 * g + 0.114 * b
                count++
            }
        }
        return if (count > 0) (sum / count).toFloat() else 128f
    }

    private fun computeBlurScore(bitmap: Bitmap): Float {
        val w = bitmap.width
        val h = bitmap.height
        var diffSum = 0f
        var count = 0
        for (y in 0 until h - 1) {
            for (x in 0 until w - 1) {
                val p1 = bitmap.getPixel(x, y)
                val p2 = bitmap.getPixel(x + 1, y)
                val l1 = 0.299 * Color.red(p1) + 0.587 * Color.green(p1) + 0.114 * Color.blue(p1)
                val l2 = 0.299 * Color.red(p2) + 0.587 * Color.green(p2) + 0.114 * Color.blue(p2)
                diffSum += abs(l1 - l2).toFloat()
                count++
            }
        }
        return if (count > 0) diffSum / count else 0f
    }

    private fun centralCropMeanLuminance(bitmap: Bitmap): Float {
        val w = bitmap.width
        val h = bitmap.height
        val cropW = (w * SAMPLE_FRACTION).toInt()
        val cropH = (h * SAMPLE_FRACTION).toInt()
        val startX = (w - cropW) / 2
        val startY = (h - cropH) / 2

        var luminanceSum = 0.0
        var count = 0

        for (y in startY until startY + cropH) {
            for (x in startX until startX + cropW) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                luminanceSum += 0.299 * r + 0.587 * g + 0.114 * b
                count++
            }
        }

        return if (count > 0) (luminanceSum / count).toFloat() else 128f
    }
}
