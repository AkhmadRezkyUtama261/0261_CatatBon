package com.example.catatbon.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.catatbon.data.local.TokenManager
import com.example.catatbon.data.remote.RetrofitClient
import com.example.catatbon.data.repository.AuthRepository
import com.example.catatbon.data.repository.CatatBonRepository
import com.example.catatbon.ui.admin.AdminScreen
import com.example.catatbon.ui.admin.AdminViewModel
import com.example.catatbon.ui.auth.AuthViewModel
import com.example.catatbon.ui.auth.LoginScreen
import com.example.catatbon.ui.auth.RegisterScreen
import com.example.catatbon.ui.contacts.ContactListScreen
import com.example.catatbon.ui.contacts.ContactViewModel
import com.example.catatbon.ui.dashboard.DashboardScreen
import com.example.catatbon.ui.dashboard.DashboardViewModel
import com.example.catatbon.ui.debts.AddDebtScreen
import com.example.catatbon.ui.debts.DebtDetailScreen
import com.example.catatbon.ui.debts.DebtListScreen
import com.example.catatbon.ui.debts.DebtViewModel

@Composable
fun CatatBonNavHost() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val tokenManager = remember { TokenManager(context.applicationContext) }
    val apiService = remember { RetrofitClient.create(tokenManager) }
    val authRepository = remember { AuthRepository(apiService, tokenManager) }
    val repository = remember { CatatBonRepository(apiService) }

    val startDestination = remember {
        when {
            !tokenManager.isLoggedIn() -> Screen.Login.route
            tokenManager.isAdmin() -> Screen.Admin.route
            else -> Screen.Dashboard.route
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            val vm = remember { AuthViewModel(authRepository) }
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = { role ->
                    val target = if (role.equals("ADMIN", ignoreCase = true)) Screen.Admin.route else Screen.Dashboard.route
                    navController.navigate(target) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            val vm = remember { AuthViewModel(authRepository) }
            RegisterScreen(
                viewModel = vm,
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Dashboard.route) {
            val vm = remember { DashboardViewModel(repository, authRepository) }
            DashboardScreen(
                viewModel = vm,
                onNavigateToContacts = { navController.navigate(Screen.Contacts.route) },
                onNavigateToDebts = { navController.navigate(Screen.Debts.route) },
                onNavigateToAddDebt = { navController.navigate(Screen.AddDebt.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Contacts.route) {
            val vm = remember { ContactViewModel(repository) }
            ContactListScreen(viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Debts.route) {
            val vm = remember { DebtViewModel(repository) }
            DebtListScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddDebt = { navController.navigate(Screen.AddDebt.route) },
                onNavigateToDetail = { id -> navController.navigate(Screen.DebtDetail.createRoute(id)) }
            )
        }

        composable(Screen.AddDebt.route) {
            val vm = remember { DebtViewModel(repository) }
            AddDebtScreen(viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.DebtDetail.route,
            arguments = listOf(navArgument("debtId") { type = NavType.IntType })
        ) { backStackEntry ->
            val debtId = backStackEntry.arguments?.getInt("debtId") ?: 0
            val vm = remember { DebtViewModel(repository) }
            DebtDetailScreen(debtId = debtId, viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Admin.route) {
            val vm = remember { AdminViewModel(repository, authRepository) }
            AdminScreen(
                viewModel = vm,
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
