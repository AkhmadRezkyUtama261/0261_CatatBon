package com.example.catatbon.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.model.ContactDto
import com.example.catatbon.data.model.DebtDto
import com.example.catatbon.data.repository.CatatBonRepository
import com.example.catatbon.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DebtListUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val debts: List<DebtDto> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "ALL",
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

data class DebtDetailUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val debt: DebtDto? = null,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class DebtViewModel(private val repository: CatatBonRepository) : ViewModel() {
    private val _listState = MutableStateFlow(DebtListUiState())
    val listState: StateFlow<DebtListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(DebtDetailUiState())
    val detailState: StateFlow<DebtDetailUiState> = _detailState.asStateFlow()

    private val _contacts = MutableStateFlow<List<ContactDto>>(emptyList())
    val contacts: StateFlow<List<ContactDto>> = _contacts.asStateFlow()

    fun loadDebts(
        search: String = _listState.value.searchQuery,
        filter: String = _listState.value.selectedFilter
    ) {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(
                isLoading = true,
                searchQuery = search,
                selectedFilter = filter,
                errorMessage = null
            )
            val statusParam = when (filter) {
                "BELUM_LUNAS" -> "BELUM_LUNAS"
                "LUNAS" -> "LUNAS"
                else -> null
            }
            val overdueParam = if (filter == "OVERDUE") true else null

            when (val result = repository.getDebts(search, statusParam, overdueParam)) {
                is Resource.Success -> _listState.value = _listState.value.copy(isLoading = false, debts = result.data)
                is Resource.Error -> _listState.value = _listState.value.copy(isLoading = false, errorMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun loadContactsForPicker(search: String = "") {
        viewModelScope.launch {
            val result = repository.getContacts(search)
            if (result is Resource.Success) {
                _contacts.value = result.data
            }
        }
    }

    fun createDebt(contactId: Int, initialAmount: Double, dueDate: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isSubmitting = true)
            when (val result = repository.createDebt(contactId, initialAmount, dueDate)) {
                is Resource.Success -> {
                    _listState.value = _listState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onSuccess()
                    loadDebts()
                }
                is Resource.Error -> _listState.value = _listState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun loadDebtDetail(debtId: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getDebtById(debtId)) {
                is Resource.Success -> _detailState.value = _detailState.value.copy(isLoading = false, debt = result.data)
                is Resource.Error -> _detailState.value = _detailState.value.copy(isLoading = false, errorMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun updateDebt(debtId: Int, initialAmount: Double?, dueDate: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isSubmitting = true)
            when (val result = repository.updateDebt(debtId, initialAmount, dueDate)) {
                is Resource.Success -> {
                    _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadDebtDetail(debtId)
                }
                is Resource.Error -> _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun payDebt(debtId: Int, amountPaid: Double, paymentDate: String, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isSubmitting = true)
            when (val result = repository.createPayment(debtId, amountPaid, paymentDate, notes)) {
                is Resource.Success -> {
                    _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadDebtDetail(debtId)
                }
                is Resource.Error -> _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun updatePayment(
        debtId: Int,
        paymentId: Int,
        amountPaid: Double?,
        paymentDate: String?,
        notes: String?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isSubmitting = true)
            when (val result = repository.updatePayment(paymentId, amountPaid, paymentDate, notes)) {
                is Resource.Success -> {
                    _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadDebtDetail(debtId)
                }
                is Resource.Error -> _detailState.value = _detailState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun deletePayment(debtId: Int, paymentId: Int) {
        viewModelScope.launch {
            when (val result = repository.deletePayment(paymentId)) {
                is Resource.Success -> {
                    _detailState.value = _detailState.value.copy(feedbackMessage = result.message)
                    loadDebtDetail(debtId)
                }
                is Resource.Error -> _detailState.value = _detailState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun deleteDebt(debtId: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.deleteDebt(debtId)) {
                is Resource.Success -> {
                    _listState.value = _listState.value.copy(feedbackMessage = result.message)
                    onDeleted()
                }
                is Resource.Error -> _detailState.value = _detailState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }


    fun updateDebtFromList(debtId: Int, initialAmount: Double?, dueDate: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isSubmitting = true)
            when (val result = repository.updateDebt(debtId, initialAmount, dueDate)) {
                is Resource.Success -> {
                    _listState.value = _listState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                    onDone()
                    loadDebts()
                }
                is Resource.Error -> _listState.value = _listState.value.copy(isSubmitting = false, feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun deleteDebtFromList(debtId: Int) {
        viewModelScope.launch {
            when (val result = repository.deleteDebt(debtId)) {
                is Resource.Success -> {
                    _listState.value = _listState.value.copy(feedbackMessage = result.message)
                    loadDebts()
                }
                is Resource.Error -> _listState.value = _listState.value.copy(feedbackMessage = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun setListFeedback(message: String) { _listState.value = _listState.value.copy(feedbackMessage = message) }
    fun clearListFeedback() { _listState.value = _listState.value.copy(feedbackMessage = null) }
    fun clearDetailFeedback() { _detailState.value = _detailState.value.copy(feedbackMessage = null) }
}