package com.tintcheck.app.ai

/**
 * Holds the result of a tint-analysis operation.
 *
 * @param vltPercentage Estimated Visible Light Transmission (0–100 %).
 * @param tintCategory  Human-readable classification per the TP scale.
 * @param confidence    Model confidence [0, 1].  Null when not available.
 * @param isDemo        True when produced by the Demo fallback engine.
 * @param engineLabel   Short label describing the engine used.
 * @param notes         Scientific disclaimer / engine notes.
 */
data class AnalysisResult(
    val vltPercentage: Float,
    val tintCategory: String,
    val confidence: Float?,
    val isDemo: Boolean,
    val engineLabel: String,
    val notes: String
)
