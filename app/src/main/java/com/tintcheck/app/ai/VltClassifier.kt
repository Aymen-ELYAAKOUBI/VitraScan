package com.tintcheck.app.ai

/**
 * Official VLT classification grid from OFPPT Projet N°5 — TintCheck.
 *
 * | Transmission lumineuse (VLT) | Classification        |
 * |------------------------------|-----------------------|
 * | 70 à 100 %                   | Très claire           |
 * | 50 à 69 %                    | Légèrement teintée    |
 * | 30 à 49 %                    | Moyennement teintée   |
 * | 15 à 29 %                    | Fortement teintée     |
 * | 0 à 14 %                     | Très fortement teintée|
 *
 * Note: values are for project classification only and do not represent
 * regulatory legal limits.
 */
object VltClassifier {

    fun classify(vlt: Float): String = when {
        vlt >= 70f -> "Très claire (70–100 %)"
        vlt >= 50f -> "Légèrement teintée (50–69 %)"
        vlt >= 30f -> "Moyennement teintée (30–49 %)"
        vlt >= 15f -> "Fortement teintée (15–29 %)"
        else       -> "Très fortement teintée (0–14 %)"
    }

    /** Returns a colour accent (0xFFRRGGBB) matching the tint level for UI use. */
    fun accentColor(vlt: Float): Long = when {
        vlt >= 70f -> 0xFF4CAF50L  // green
        vlt >= 50f -> 0xFF8BC34AL  // light-green
        vlt >= 30f -> 0xFFFFC107L  // amber
        vlt >= 15f -> 0xFFFF9800L  // orange
        else       -> 0xFFF44336L  // red
    }
}
