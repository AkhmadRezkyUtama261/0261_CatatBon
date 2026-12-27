package com.example.catatbon.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.model.AdminCreateUserRequest
import com.example.catatbon.data.model.AdminUpdateUserRequest
import com.example.catatbon.data.model.UserDto
import com.example.catatbon.data.repository.AuthRepository
import com.example.catatbon.data.repository.CatatBonRepository
import com.example.catatbon.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "ALL",
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class AdminViewModel(
    private val repository: CatatBonRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    val currentUserId: Int
        get() = authRepository.getUserId()

    fun loadUsers(
        search: String = _uiState.value.searchQuery,
        status: String = _uiState.value.selectedStatus
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, searchQuery = search, selectedStatus = status, errorMessage = null)
            val statusParam = if (status == "ALL") null else status
            when (val result = repository.getAdminUsers(search, statusParam)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(isLoading = false, users = result.data)
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun createUser(name: String, email: String, password: String, role: String, status: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            when (val result = repository.createAdminUser(AdminCreateUserRequest(name.trim(), email.trim(), password, role, status))) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadUsers()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun updateUser(
        id: Int,
        name: String,
        email: String,
        password: String?,
        role: String,
        status: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            val req = AdminUpdateUserRequest(
                name = name.trim(),
                email = email.trim(),
                password = password?.ifBlank { null },
                role = role,
                status = status
            )
            when (val result = repository.updateAdminUser(id, req)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadUsers()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun verifyUser(id: Int) = runAction { repository.verifyUser(id) }
    fun freezeUser(id: Int) {
        if (id == currentUserId) {
            _uiState.value = _uiState.value.copy(feedbackMessage = "Admin tidak dapat membekukan akunnya sendiri.")
            return
        }
        runAction { repository.freezeUser(id) }
    }
    fun activateUser(id: Int) = runAction { repository.activateUser(id) }

    fun deleteUser(id: Int) {
        if (id == currentUserId) {
            _uiState.value = _uiState.value.copy(feedbackMessage = "Admin tidak dapat menghapus akunnya sendiri.")
            return
        }
        viewModelScope.launch {
            when (val result = repository.deleteAdminUser(id)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                    loadUsers()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    private fun runAction(block: suspend () -> Resource<UserDto>) {
        viewModelScope.launch {
            when (val result = block()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                    loadUsers()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun showFeedback(msg: String) { _uiState.value = _uiState.value.copy(feedbackMessage = msg) }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }

    fun clearFeedback() { _uiState.value = _uiState.value.copy(feedbackMessage = null) }
}