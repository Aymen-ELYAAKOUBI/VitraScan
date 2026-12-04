package com.tintcheck.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tintcheck.app.data.entity.AnalysisEntity
import com.tintcheck.app.data.repository.AnalysisRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AnalysisRepository(application)

    val historyList: StateFlow<List<AnalysisEntity>> = repository.allAnalyses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun deleteItem(item: AnalysisEntity) {
        viewModelScope.launch(Dispatchers.IO) { repository.delete(item) }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) { repository.clearAll() }
    }
}
