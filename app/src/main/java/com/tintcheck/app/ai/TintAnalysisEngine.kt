package com.tintcheck.app.ai

import android.content.Context
import android.net.Uri

interface TintAnalysisEngine {
    suspend fun analyze(context: Context, imageUri: Uri?): AnalysisResult
}
