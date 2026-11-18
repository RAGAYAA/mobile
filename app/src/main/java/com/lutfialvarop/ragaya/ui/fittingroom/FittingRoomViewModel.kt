package com.lutfialvarop.ragaya.ui.fittingroom

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.remote.dto.GarmentDto
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FittingRoomUiState(
    val hasReferenceImage: Boolean = false,
    val referenceImageUrl: String? = null,
    val garments: List<GarmentDto> = emptyList(),
    val selectedCategory: String = "Tops",
    val selectedGarmentId: String? = null,
    val generatedImageUrl: String? = null,
    val currentHistoryId: String? = null,
    val isLoading: Boolean = false,
    val isGeneratingTryOn: Boolean = false,
    val errorMessage: String? = null,
    val isSavedSuccess: Boolean = false
)

class FittingRoomViewModel(private val repository: RagayaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(FittingRoomUiState())
    val uiState: StateFlow<FittingRoomUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (!token.isNullOrBlank()) {
                loadInitialData()
            }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (token.isNullOrBlank()) return@launch

            _uiState.update { it.copy(isLoading = true) }
            repository.fetchCurrentUser().onSuccess { user ->
                val hasPhoto = user.hasReferencePhoto || !user.referencePhotoUrl.isNullOrBlank()
                _uiState.update {
                    it.copy(
                        hasReferenceImage = hasPhoto,
                        referenceImageUrl = user.referencePhotoUrl
                    )
                }
            }
            loadGarmentsByCategory(_uiState.value.selectedCategory)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (!token.isNullOrBlank()) {
                loadGarmentsByCategory(category)
            }
        }
    }

    private suspend fun loadGarmentsByCategory(category: String) {
        repository.getGarments(category).onSuccess { items ->
            _uiState.update { it.copy(garments = items) }
        }
    }

    fun uploadReferencePhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.uploadReferencePhoto(context, uri)
                .onSuccess { photoUrl ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasReferenceImage = true,
                            referenceImageUrl = photoUrl
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun tryOnGarment(garmentId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedGarmentId = garmentId,
                    isGeneratingTryOn = true,
                    errorMessage = null,
                    isSavedSuccess = false
                )
            }
            repository.generateAndPollTryOn(garmentId)
                .onSuccess { statusDto ->
                    _uiState.update {
                        it.copy(
                            isGeneratingTryOn = false,
                            generatedImageUrl = statusDto.resultImageUrl,
                            currentHistoryId = statusDto.id
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isGeneratingTryOn = false, errorMessage = err.message) }
                }
        }
    }

    fun saveCurrentOutfit() {
        val tryOnId = _uiState.value.currentHistoryId ?: return
        viewModelScope.launch {
            repository.saveTryOnOutfit(tryOnId).onSuccess {
                _uiState.update { it.copy(isSavedSuccess = true) }
            }
        }
    }
}