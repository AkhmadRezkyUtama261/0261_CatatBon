package com.example.catatbon.data.model

import com.google.gson.annotations.SerializedName

data class DebtContactDto(
    val id: Int,
    val name: String,
    val address: String? = null,
    @SerializedName("phone_number") val phoneNumber: String? = null
)

data class DebtDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("contact_id") val contactId: Int,
    @SerializedName("initial_amount") val initialAmount: Double,
    @SerializedName("remaining_amount") val remainingAmount: Double,
    @SerializedName("due_date") val dueDate: String,
    val status: String,
    @SerializedName("is_overdue") val isOverdue: Boolean = false,
    @SerializedName("overdue_label") val overdueLabel: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val contact: DebtContactDto? = null,
    val payments: List<PaymentDto>? = null
)

data class CreateDebtRequest(
    @SerializedName("contact_id") val contactId: Int,
    @SerializedName("initial_amount") val initialAmount: Double,
    @SerializedName("due_date") val dueDate: String
)

data class UpdateDebtRequest(
    @SerializedName("initial_amount") val initialAmount: Double? = null,
    @SerializedName("due_date") val dueDate: String? = null
)
