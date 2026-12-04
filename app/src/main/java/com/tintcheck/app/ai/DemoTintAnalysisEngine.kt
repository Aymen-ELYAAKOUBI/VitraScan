package com.tintcheck.app.ai

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.delay

/**
 * DemoTintAnalysisEngine — used ONLY when the real image cannot be decoded
 * and no TFLite model is present.
 *
 * Returns a clearly-labeled DEMO MODE result. Never used to impersonate
 * real AI predictions.
 */
class DemoTintAnalysisEngine : TintAnalysisEngine {

    override suspend fun analyze(context: Context, imageUri: Uri?): AnalysisResult {
        delay(800)
        // Fixed demo value — clearly communicated to user
        val vlt = 35f
        return AnalysisResult(
            vltPercentage = vlt,
            tintCategory = VltClassifier.classify(vlt),
            confidence = null,
            isDemo = true,
            engineLabel = "DEMO MODE",
            notes = "DEMO MODE — Aucune image réelle n'a pu être décodée.\n\n" +
                    "Le modèle TFLite (assets/models/tintcheck_model.tflite) est absent.\n\n" +
                    "Spécifications requises du modèle :\n" +
                    "• Entrée : [1, 224, 224, 3] Float32 (image RGB normalisée)\n" +
                    "• Sortie : [1, 1] Float32 (VLT estimé, 0–100)\n\n" +
                    "⚠ Les résultats sont des estimations. Pas une mesure certifiée."
        )
    }
}
