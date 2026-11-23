package com.lutfialvarop.ragaya.ui.wardrobe

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.remote.dto.ExtractionPreviewDto
import com.lutfialvarop.ragaya.data.remote.dto.GarmentDto
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WardrobeUiState(
    val garments: List<GarmentDto> = emptyList(),
    val selectedCategory: String = "All",
    val isLoading: Boolean = false,
    val isExtractingUrl: Boolean = false,
    val isSavingExtraction: Boolean = false,
    val extractedPreview: ExtractionPreviewDto? = null,
    val errorMessage: String? = null
)

class WardrobeViewModel(private val repository: RagayaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WardrobeUiState())
    val uiState: StateFlow<WardrobeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (!token.isNullOrBlank()) {
                fetchGarments()
            }
        }
    }

    fun fetchGarments(category: String = _uiState.value.selectedCategory) {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (token.isNullOrBlank()) return@launch

            _uiState.update { it.copy(isLoading = true, selectedCategory = category) }
            repository.getGarments(category)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, garments = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun extractFromUrl(url: String) {
        if (url.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExtractingUrl = true, errorMessage = null, extractedPreview = null) }
            repository.extractGarmentFromUrl(url)
                .onSuccess { preview ->
                    _uiState.update { it.copy(isExtractingUrl = false, extractedPreview = preview) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isExtractingUrl = false, errorMessage = err.message) }
                }
        }
    }

    fun confirmSaveExtractedGarment(isOwned: Boolean = true, onSuccess: () -> Unit) {
        val preview = _uiState.value.extractedPreview ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExtraction = true, errorMessage = null) }
            repository.saveExtractedGarment(preview, isOwned)
                .onSuccess {
                    _uiState.update { it.copy(isSavingExtraction = false, extractedPreview = null) }
                    fetchGarments()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSavingExtraction = false, errorMessage = err.message) }
                }
        }
    }

    fun addManualGarment(
        context: Context,
        title: String,
        brand: String?,
        price: String?,
        category: String,
        isOwned: Boolean,
        imageUri: Uri,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.addGarmentManual(context, title, brand, price, category, isOwned, imageUri)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    fetchGarments()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetFormState() {
        _uiState.update { it.copy(errorMessage = null, extractedPreview = null) }
    }

    fun deleteGarment(garmentId: String) {
        viewModelScope.launch {
            repository.deleteGarment(garmentId).onSuccess {
                fetchGarments()
            }
        }
    }
}