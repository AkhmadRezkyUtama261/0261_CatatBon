package com.example.catatbon.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object Contacts : Screen("contacts")
    data object Debts : Screen("debts")
    data object AddDebt : Screen("add_debt")
    data object DebtDetail : Screen("debt_detail/{debtId}") {
        fun createRoute(debtId: Int) = "debt_detail/$debtId"
    }
    data object CsvReports : Screen("csv_reports")
    data object Profile : Screen("profile")
    data object Admin : Screen("admin")
}