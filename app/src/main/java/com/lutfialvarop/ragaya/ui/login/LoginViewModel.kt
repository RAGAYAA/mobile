package com.lutfialvarop.ragaya.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Success(val hasReferenceImage: Boolean) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel(
    private val repository: RagayaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // null = masih mengecek DataStore saat splash awal, true = sudah login, false = belum login
    val isLoggedIn: StateFlow<Boolean?> = repository.tokenManager.accessTokenFlow
        .map { token -> !token.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun authenticateWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.loginWithGoogle(idToken)
                .onSuccess { user ->
                    _uiState.value = LoginUiState.Success(
                        hasReferenceImage = user.hasReferencePhoto || !user.referencePhotoUrl.isNullOrBlank()
                    )
                }
                .onFailure { err ->
                    _uiState.value = LoginUiState.Error(
                        err.message ?: "Autentikasi Google gagal"
                    )
                }
        }
    }

    fun setError(message: String) {
        _uiState.value = LoginUiState.Error(message)
    }

    fun logout() {
        viewModelScope.launch {
            repository.tokenManager.clearSession()
            _uiState.value = LoginUiState.Idle
        }
    }
}