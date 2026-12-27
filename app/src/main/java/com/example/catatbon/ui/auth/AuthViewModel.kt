package com.example.catatbon.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.repository.AuthRepository
import com.example.catatbon.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loggedInRole: String? = null
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Format email tidak valid.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.login(trimmedEmail, password)) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        successMessage = result.message,
                        loggedInRole = result.data.user.role
                    )
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(isLoading = false, errorMessage = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccessClear: () -> Unit = {}
    ) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isBlank() || trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Format email tidak valid.")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState(errorMessage = "Password minimal 6 karakter.")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = AuthUiState(errorMessage = "Konfirmasi password tidak cocok.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.register(trimmedName, trimmedEmail, password, confirmPassword)) {
                is Resource.Success -> {
                    onSuccessClear()
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        successMessage = result.message.ifBlank {
                            "Registrasi berhasil! Akun Anda berstatus PENDING menunggu verifikasi Admin."
                        }
                    )
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(isLoading = false, errorMessage = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun showInfoError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}