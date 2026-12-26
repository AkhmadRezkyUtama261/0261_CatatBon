package com.example.catatbon.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.model.ContactDto
import com.example.catatbon.data.repository.CatatBonRepository
import com.example.catatbon.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContactUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val contacts: List<ContactDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class ContactViewModel(private val repository: CatatBonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun loadContacts(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, searchQuery = search, errorMessage = null)
            when (val result = repository.getContacts(search)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(isLoading = false, contacts = result.data)
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun saveContact(id: Int?, name: String, address: String, phone: String, onSaved: () -> Unit) {
        if (name.isBlank() || address.isBlank() || phone.isBlank()) {
            _uiState.value = _uiState.value.copy(feedbackMessage = "Nama, alamat, dan nomor telepon wajib diisi.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            val result = if (id == null) {
                repository.createContact(name.trim(), address.trim(), phone.trim())
            } else {
                repository.updateContact(id, name.trim(), address.trim(), phone.trim())
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onSaved()
                    loadContacts()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            when (val result = repository.deleteContact(id)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                    loadContacts()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun clearFeedback() { _uiState.value = _uiState.value.copy(feedbackMessage = null) }
}