package com.example.catatbon.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.repository.AuthRepository
import com.example.catatbon.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val name: String = "",
    val email: String = "",
    val role: String = "USER",
    val status: String = "ACTIVE",
    val createdAt: String = "",
    val errorMessage: String? = null
)

class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(
        ProfileUiState(
            name = authRepository.getUserName(),
            email = authRepository.getUserEmail(),
            role = authRepository.getUserRole(),
            status = authRepository.getUserStatus(),
            createdAt = authRepository.getUserCreatedAt()
        )
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.getMe()) {
                is Resource.Success -> {
                    val user = result.data
                    _uiState.value = ProfileUiState(
                        isLoading = false,
                        name = user.name,
                        email = user.email,
                        role = user.role,
                        status = user.status,
                        createdAt = user.createdAt ?: ""
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}