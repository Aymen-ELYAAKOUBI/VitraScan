package com.tintcheck.app.data.entity

data class AnalysisEntity(
    val id: Long = 0L,
    val imageUri: String,
    val timestamp: Long,
    val vltPercentage: Float,
    val tintCategory: String,
    val confidence: Float,
    val isDemo: Boolean,
    val notes: String
)
