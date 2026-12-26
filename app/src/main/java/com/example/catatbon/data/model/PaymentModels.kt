package com.example.catatbon.data.model

import com.google.gson.annotations.SerializedName

data class PaymentDto(
    val id: Int,
    @SerializedName("debt_id") val debtId: Int,
    @SerializedName("amount_paid") val amountPaid: Double,
    @SerializedName("payment_date") val paymentDate: String,
    val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class CreatePaymentRequest(
    @SerializedName("debt_id") val debtId: Int,
    @SerializedName("amount_paid") val amountPaid: Double,
    @SerializedName("payment_date") val paymentDate: String,
    val notes: String? = null
)

data class UpdatePaymentRequest(
    @SerializedName("amount_paid") val amountPaid: Double? = null,
    @SerializedName("payment_date") val paymentDate: String? = null,
    val notes: String? = null
)

data class DebtBalanceDto(
    val id: Int,
    @SerializedName("initial_amount") val initialAmount: Double,
    @SerializedName("total_paid") val totalPaid: Double,
    @SerializedName("remaining_amount") val remainingAmount: Double,
    val status: String
)

data class PaymentActionData(
    val payment: PaymentDto,
    val debt: DebtBalanceDto
)

data class DeletePaymentData(
    val debt: DebtBalanceDto
)
