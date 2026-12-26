package com.example.catatbon.ui.auth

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
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.login(email.trim(), password)) {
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

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi.")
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
            when (val result = authRepository.register(name.trim(), email.trim(), password, confirmPassword)) {
                is Resource.Success -> {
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

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
