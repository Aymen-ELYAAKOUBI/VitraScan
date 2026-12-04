package com.tintcheck.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tintcheck.app.ai.AnalysisResult
import com.tintcheck.app.ai.GeminiTintAnalysisEngine
import com.tintcheck.app.data.entity.AnalysisEntity
import com.tintcheck.app.data.repository.AnalysisRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class AnalysisState {
    object Idle : AnalysisState()
    object Analyzing : AnalysisState()
    data class Success(val result: AnalysisResult, val savedId: Long) : AnalysisState()
    data class Error(val message: String) : AnalysisState()
}

class AnalysisViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AnalysisRepository(application)

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisState>(AnalysisState.Idle)
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    // Convenience accessor used by ResultsScreen
    val latestResult: StateFlow<AnalysisResult?>
        get() = MutableStateFlow(
            (_analysisState.value as? AnalysisState.Success)?.result
        ).also { flow ->
            viewModelScope.launch {
                _analysisState.collect { state ->
                    flow.value = (state as? AnalysisState.Success)?.result
                }
            }
        }

    fun setSelectedImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
        _analysisState.value = AnalysisState.Idle
    }

    /** Validates image quality before analysis. */
    fun validateImageQuality(uri: Uri, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx = getApplication<Application>()
                var isValid = false
                var message = "Validation réussie."

                if (uri.scheme == "file") {
                    val file = java.io.File(uri.path ?: "")
                    if (file.exists() && file.length() > 1024L) {
                        isValid = true
                    } else {
                        message = "Fichier introuvable ou trop petit (< 1 Ko)."
                    }
                } else {
                    val cursor = ctx.contentResolver.query(uri, null, null, null, null)
                    var size = 0L
                    cursor?.use {
                        val idx = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
                        if (it.moveToFirst() && idx >= 0) size = it.getLong(idx)
                    }
                    isValid = (size > 1024L)
                    if (!isValid) message = "Image inaccessible ou trop petite."
                }

                withContext(Dispatchers.Main) { onResult(isValid, message) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Erreur de validation : ${e.localizedMessage}")
                }
            }
        }
    }

    /** Runs the full analysis pipeline using Gemini AI and persists the result. */
    fun performAnalysis(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _analysisState.value = AnalysisState.Analyzing
            try {
                val ctx = getApplication<Application>()
                val engine = GeminiTintAnalysisEngine()
                val result = engine.analyze(ctx, uri)

                val entity = AnalysisEntity(
                    imageUri = uri.toString(),
                    timestamp = System.currentTimeMillis(),
                    vltPercentage = result.vltPercentage,
                    tintCategory = result.tintCategory,
                    confidence = result.confidence ?: -1f,
                    isDemo = result.isDemo,
                    notes = result.notes
                )
                val savedId = repository.insert(entity)

                withContext(Dispatchers.Main) {
                    _analysisState.value = AnalysisState.Success(result, savedId)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _analysisState.value = AnalysisState.Error(
                        e.localizedMessage ?: "Erreur inconnue lors de l'analyse."
                    )
                }
            }
        }
    }

        fun resetState() {
        _analysisState.value = AnalysisState.Idle
    }
}
