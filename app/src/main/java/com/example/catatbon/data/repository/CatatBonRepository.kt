package com.example.catatbon.data.repository

import com.example.catatbon.data.model.AdminCreateUserRequest
import com.example.catatbon.data.model.AdminUpdateUserRequest
import com.example.catatbon.data.model.ContactDto
import com.example.catatbon.data.model.ContactRequest
import com.example.catatbon.data.model.CreateDebtRequest
import com.example.catatbon.data.model.CreatePaymentRequest
import com.example.catatbon.data.model.DashboardSummaryDto
import com.example.catatbon.data.model.DebtDto
import com.example.catatbon.data.model.DeletePaymentData
import com.example.catatbon.data.model.PaymentActionData
import com.example.catatbon.data.model.UpdateDebtRequest
import com.example.catatbon.data.model.UpdatePaymentRequest
import com.example.catatbon.data.model.UserDto
import com.example.catatbon.data.remote.CatatBonApiService

class CatatBonRepository(private val api: CatatBonApiService) {
    // === Dashboard ===
    suspend fun getDashboardSummary(): Resource<DashboardSummaryDto> =
        SafeApiCaller.execute { api.getDashboardSummary() }

    // === Contacts ===
    suspend fun getContacts(search: String? = null): Resource<List<ContactDto>> =
        SafeApiCaller.execute { api.getContacts(search?.ifBlank { null }) }

    suspend fun createContact(name: String, address: String, phone: String): Resource<ContactDto> =
        SafeApiCaller.execute { api.createContact(ContactRequest(name, address, phone)) }

    suspend fun updateContact(
        id: Int,
        name: String,
        address: String,
        phone: String
    ): Resource<ContactDto> =
        SafeApiCaller.execute { api.updateContact(id, ContactRequest(name, address, phone)) }

    suspend fun deleteContact(id: Int): Resource<String> =
        SafeApiCaller.executeMessageOnly { api.deleteContact(id) }

    // === Debts ===
    suspend fun getDebts(
        search: String? = null,
        status: String? = null,
        overdue: Boolean? = null
    ): Resource<List<DebtDto>> =
        SafeApiCaller.execute {
            api.getDebts(
                search = search?.ifBlank { null },
                status = status?.ifBlank { null },
                overdue = overdue
            )
        }

    suspend fun getDebtById(id: Int): Resource<DebtDto> =
        SafeApiCaller.execute { api.getDebtById(id) }

    suspend fun createDebt(
        contactId: Int,
        initialAmount: Double,
        dueDate: String
    ): Resource<DebtDto> =
        SafeApiCaller.execute { api.createDebt(CreateDebtRequest(contactId, initialAmount, dueDate)) }

    suspend fun updateDebt(
        id: Int,
        initialAmount: Double? = null,
        dueDate: String? = null
    ): Resource<DebtDto> =
        SafeApiCaller.execute { api.updateDebt(id, UpdateDebtRequest(initialAmount, dueDate)) }

    suspend fun deleteDebt(id: Int): Resource<String> =
        SafeApiCaller.executeMessageOnly { api.deleteDebt(id) }

    // === Payments ===
    suspend fun createPayment(
        debtId: Int,
        amountPaid: Double,
        paymentDate: String,
        notes: String? = null
    ): Resource<PaymentActionData> =
        SafeApiCaller.execute {
            api.createPayment(CreatePaymentRequest(debtId, amountPaid, paymentDate, notes))
        }

    suspend fun updatePayment(
        paymentId: Int,
        amountPaid: Double?,
        paymentDate: String?,
        notes: String?
    ): Resource<PaymentActionData> =
        SafeApiCaller.execute {
            api.updatePayment(paymentId, UpdatePaymentRequest(amountPaid, paymentDate, notes))
        }

    suspend fun deletePayment(paymentId: Int): Resource<DeletePaymentData> =
        SafeApiCaller.execute { api.deletePayment(paymentId) }

    // === Admin ===
    suspend fun getAdminUsers(
        search: String? = null,
        status: String? = null
    ): Resource<List<UserDto>> =
        SafeApiCaller.execute {
            api.getAdminUsers(search = search?.ifBlank { null }, status = status?.ifBlank { null })
        }

    suspend fun createAdminUser(request: AdminCreateUserRequest): Resource<UserDto> =
        SafeApiCaller.execute { api.createAdminUser(request) }

    suspend fun updateAdminUser(id: Int, request: AdminUpdateUserRequest): Resource<UserDto> =
        SafeApiCaller.execute { api.updateAdminUser(id, request) }

    suspend fun verifyUser(id: Int): Resource<UserDto> =
        SafeApiCaller.execute { api.verifyUser(id) }

    suspend fun freezeUser(id: Int): Resource<UserDto> =
        SafeApiCaller.execute { api.freezeUser(id) }

    suspend fun activateUser(id: Int): Resource<UserDto> =
        SafeApiCaller.execute { api.activateUser(id) }

    suspend fun deleteAdminUser(id: Int): Resource<String> =
        SafeApiCaller.executeMessageOnly { api.deleteAdminUser(id) }
}
