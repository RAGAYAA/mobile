package com.lutfialvarop.ragaya.ui.setting

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.remote.dto.UserDto
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserDto? = null,
    val isLoading: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val errorMessage: String? = null
)

class ProfileViewModel(private val repository: RagayaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            val token = repository.tokenManager.accessTokenFlow.first()
            if (token.isNullOrBlank()) return@launch

            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.fetchCurrentUser()
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, user = user) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateReferencePhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPhoto = true, errorMessage = null) }
            repository.uploadReferencePhoto(context, uri)
                .onSuccess {
                    _uiState.update { it.copy(isUploadingPhoto = false) }
                    loadProfile()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isUploadingPhoto = false, errorMessage = err.message) }
                }
        }
    }
}