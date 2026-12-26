package com.example.catatbon.data.model

import com.google.gson.annotations.SerializedName

data class BreakdownItemDto(
    val count: Int = 0,
    val amount: Double = 0.0
)

data class DashboardBreakdownDto(
    @SerializedName("belum_lunas") val belumLunas: BreakdownItemDto = BreakdownItemDto(),
    val lunas: BreakdownItemDto = BreakdownItemDto(),
    val overdue: BreakdownItemDto = BreakdownItemDto()
)

data class DashboardSummaryDto(
    @SerializedName("as_of_date") val asOfDate: String = "",
    @SerializedName("total_active_debtors") val totalActiveDebtors: Int = 0,
    @SerializedName("total_remaining_debt") val totalRemainingDebt: Double = 0.0,
    @SerializedName("total_initial_debt") val totalInitialDebt: Double = 0.0,
    @SerializedName("total_collected") val totalCollected: Double = 0.0,
    @SerializedName("total_debts_count") val totalDebtsCount: Int = 0,
    val breakdown: DashboardBreakdownDto = DashboardBreakdownDto()
)
