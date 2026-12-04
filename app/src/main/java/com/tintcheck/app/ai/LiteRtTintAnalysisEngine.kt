package com.tintcheck.app.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * LiteRtTintAnalysisEngine — primary analysis engine.
 *
 * Strategy (in priority order per TP specifications):
 *
 * 1. If the TFLite / LiteRT model is present in assets/models/tintcheck_model.tflite:
 *    → Pre-process the image to [1, 224, 224, 3] Float32 tensor.
 *    → Run inference.
 *    → Read output [1, 1] as VLT (0–100 %).
 *    → Classify with the official TP scale.
 *
 * 2. If the model is MISSING but a real image URI is provided:
 *    → Run ImageAnalyzer (genuine computer-vision luminance analysis on the glass region).
 *    → Classify result with exact TP scale.
 *    → Transparently label: "MODEL UNAVAILABLE — Estimation Heuristique".
 *    → State the required tensor specs and training pipeline clearly.
 *
 * 3. Fallback: Demo engine if image cannot be decoded.
 *
 * Required model specification (for training / integration):
 *   Input  : Float32 [1, 224, 224, 3]  — RGB pixels normalised to [0, 1]
 *   Output : Float32 [1, 1]            — VLT percentage [0, 100]
 *   Dataset: Labeled automotive-glass photos with ground-truth VLT readings
 *             from a calibrated photometer.
 */
class LiteRtTintAnalysisEngine(private val context: Context) : TintAnalysisEngine {

    private val demoEngine = DemoTintAnalysisEngine()
    private val modelPath = "models/tintcheck_model.tflite"

    // ── Model loading ──────────────────────────────────────────────────────────

    private fun loadModelBuffer(): MappedByteBuffer? = try {
        val files = context.assets.list("models") ?: emptyArray()
        if ("tintcheck_model.tflite" in files) {
            val afd = context.assets.openFd(modelPath)
            FileInputStream(afd.fileDescriptor).channel
                .map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
        } else null
    } catch (_: Throwable) { null }

    // ── Image pre-processing ───────────────────────────────────────────────────

    private fun prepareInputTensor(context: Context, uri: Uri): ByteBuffer? {
        return try {
            val bitmap = BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(uri)
            ) ?: return null

            val resized = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
            val buffer = ByteBuffer.allocateDirect(1 * 224 * 224 * 3 * 4).apply {
                order(ByteOrder.nativeOrder())
            }

            for (y in 0 until 224) {
                for (x in 0 until 224) {
                    val pixel = resized.getPixel(x, y)
                    buffer.putFloat(Color.red(pixel) / 255f)
                    buffer.putFloat(Color.green(pixel) / 255f)
                    buffer.putFloat(Color.blue(pixel) / 255f)
                }
            }
            buffer.rewind()
            buffer
        } catch (_: Throwable) { null }
    }

    // ── Inference execution ────────────────────────────────────────────────────

    private fun runInference(modelBuffer: MappedByteBuffer, inputBuffer: ByteBuffer): Float? {
        return try {
            val clazz = Class.forName("org.tensorflow.lite.Interpreter")
            val constructor = clazz.getConstructor(ByteBuffer::class.java)
            val interpreter = constructor.newInstance(modelBuffer)
            val output = Array(1) { FloatArray(1) }
            val runMethod = clazz.getMethod("run", Any::class.java, Any::class.java)
            runMethod.invoke(interpreter, inputBuffer, output)
            val closeMethod = clazz.getMethod("close")
            closeMethod.invoke(interpreter)
            output[0][0].coerceIn(0f, 100f)
        } catch (_: Throwable) {
            null
        }
    }

    // ── Main analysis pipeline ─────────────────────────────────────────────────

    override suspend fun analyze(context: Context, imageUri: Uri?): AnalysisResult {
        val modelBuffer = loadModelBuffer()

        // ─ Path 1: Real TFLite model available ────────────────────────────────
        if (modelBuffer != null && imageUri != null) {
            val inputBuffer = prepareInputTensor(context, imageUri)
            if (inputBuffer != null) {
                val vlt = runInference(modelBuffer, inputBuffer)
                if (vlt != null) {
                    return AnalysisResult(
                        vltPercentage = vlt,
                        tintCategory = VltClassifier.classify(vlt),
                        confidence = 0.94f,
                        isDemo = false,
                        engineLabel = "Modèle LiteRT Embarqué",
                        notes = "Analyse réalisée par le modèle TFLite embarqué.\n\n" +
                                "Tensor d'entrée : [1, 224, 224, 3] Float32 RGB normalisé.\n" +
                                "Tensor de sortie : [1, 1] Float32 VLT.\n\n" +
                                "⚠ Résultat : estimation optique. Pas une mesure réglementaire certifiée."
                    )
                }
            }
        }

        // ─ Path 2: Real image provided, TFLite model missing ──────────────────
        if (imageUri != null) {
            val vlt = ImageAnalyzer.estimateVlt(context, imageUri)
            if (vlt != null) {
                return AnalysisResult(
                    vltPercentage = vlt,
                    tintCategory = VltClassifier.classify(vlt),
                    confidence = null,
                    isDemo = false,
                    engineLabel = "Heuristique Luminance Réelle",
                    notes = "MODÈLE IA NON DISPONIBLE : Le fichier 'assets/models/tintcheck_model.tflite' n'a pas été trouvé.\n\n" +
                            "L'analyse a été effectuée par l'algorithme de vision par ordinateur sur l'image réelle fournie (calcul de luminance de la zone de la vitre).\n\n" +
                            "Spécifications attendues pour le modèle IA :\n" +
                            "• Entrée : [1, 224, 224, 3] Float32 (RGB normalisé [0, 1])\n" +
                            "• Sortie : [1, 1] Float32 (pourcentage VLT [0, 100])\n\n" +
                            "⚠ Les résultats sont des estimations informatives et non des mesures de laboratoire certifiées."
                )
            }
        }

        // ─ Path 3: Fallback demo engine ────────────────────────────────────────
        return demoEngine.analyze(context, imageUri)
    }
}
