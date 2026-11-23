package com.lutfialvarop.ragaya.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.remote.dto.OutfitDto
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ExploreUiState(
    val outfits: List<OutfitDto> = emptyList(),
    val selectedSource: String = "All", // All, STYLIST, TRY_ON
    val isLoading: Boolean = false,
    val selectedOutfit: OutfitDto? = null,
    val isLoadingDetail: Boolean = false,
    val errorMessage: String? = null
)

class ExploreViewModel(private val repository: RagayaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        loadOutfits()
    }

    fun loadOutfits(source: String = _uiState.value.selectedSource) {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (token.isNullOrBlank()) return@launch

            _uiState.update { it.copy(isLoading = true, selectedSource = source, errorMessage = null) }
            repository.getOutfits(source)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, outfits = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun openOutfitDetail(outfit: OutfitDto) {
        // Tampilkan data yang sudah ada secara instan, lalu fetch detail lengkap dari server
        _uiState.update { it.copy(selectedOutfit = outfit, isLoadingDetail = true) }
        viewModelScope.launch {
            repository.getOutfitDetail(outfit.id)
                .onSuccess { freshOutfit ->
                    _uiState.update { it.copy(selectedOutfit = freshOutfit, isLoadingDetail = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingDetail = false) }
                }
        }
    }

    fun clearSelectedOutfit() {
        _uiState.update { it.copy(selectedOutfit = null, isLoadingDetail = false) }
    }

    fun deleteOutfit(outfitId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteOutfit(outfitId).onSuccess {
                if (_uiState.value.selectedOutfit?.id == outfitId) {
                    clearSelectedOutfit()
                }
                loadOutfits()
                onDeleted()
            }
        }
    }
}