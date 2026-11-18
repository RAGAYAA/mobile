package com.lutfialvarop.ragaya.ui.stylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.remote.dto.StylistHistoryDto
import com.lutfialvarop.ragaya.data.remote.dto.StylistResultDto
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StylistUiState {
    data object Idle : StylistUiState
    data object Generating : StylistUiState
    data class Success(val result: StylistResultDto) : StylistUiState
    data class Error(val message: String) : StylistUiState
}

class StylistViewModel(private val repository: RagayaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<StylistUiState>(StylistUiState.Idle)
    val uiState: StateFlow<StylistUiState> = _uiState.asStateFlow()

    private val _history = MutableStateFlow<List<StylistHistoryDto>>(emptyList())
    val history: StateFlow<List<StylistHistoryDto>> = _history.asStateFlow()

    fun submitPrompt(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _uiState.value = StylistUiState.Generating
            repository.generateOutfitRecommendation(prompt)
                .onSuccess { _uiState.value = StylistUiState.Success(it) }
                .onFailure { _uiState.value = StylistUiState.Error(it.message ?: "Gagal membuat rekomendasi") }
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            repository.getStylistHistory().onSuccess { _history.value = it }
        }
    }

    fun resetState() {
        _uiState.value = StylistUiState.Idle
    }
}