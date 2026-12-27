package com.example.catatbon.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.catatbon.ui.profile.ProfileScreen
import com.example.catatbon.ui.profile.ProfileViewModel
import com.example.catatbon.ui.reports.CsvReportScreen
import com.example.catatbon.ui.reports.CsvReportViewModel

private class SimpleViewModelFactory<T : ViewModel>(
    private val creator: () -> T
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}

@Composable
fun CatatBonNavHost() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val tokenManager = remember { TokenManager(context.applicationContext) }
    val apiService = remember { RetrofitClient.create(tokenManager) }
    val authRepository = remember { AuthRepository(apiService, tokenManager) }
    val repository = remember { CatatBonRepository(apiService) }
    var sessionExpiredNotice by remember { mutableStateOf(false) }
    var registrationSuccessMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(tokenManager) {
        tokenManager.sessionExpiredEvents.collect {
            sessionExpiredNotice = true
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination = remember {
        when {
            !tokenManager.isLoggedIn() -> Screen.Login.route
            tokenManager.isAdmin() -> Screen.Admin.route
            else -> Screen.Dashboard.route
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            val vm: AuthViewModel = viewModel(factory = SimpleViewModelFactory { AuthViewModel(authRepository) })
            LoginScreen(
                viewModel = vm,
                sessionExpiredNotice = sessionExpiredNotice,
                onConsumeSessionNotice = { sessionExpiredNotice = false },
                registrationSuccessMessage = registrationSuccessMessage,
                onConsumeRegistrationNotice = { registrationSuccessMessage = null },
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
            val vm: AuthViewModel = viewModel(factory = SimpleViewModelFactory { AuthViewModel(authRepository) })
            RegisterScreen(
                viewModel = vm,
                onRegisterSuccess = { msg ->
                    registrationSuccessMessage = msg
                    navController.popBackStack()
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Dashboard.route) {
            val vm: DashboardViewModel = viewModel(factory = SimpleViewModelFactory { DashboardViewModel(repository, authRepository) })
            DashboardScreen(
                viewModel = vm,
                onNavigateToContacts = { navController.navigate(Screen.Contacts.route) },
                onNavigateToDebts = { navController.navigate(Screen.Debts.route) },
                onNavigateToAddDebt = { navController.navigate(Screen.AddDebt.route) },
                onNavigateToCsvReports = { navController.navigate(Screen.CsvReports.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onLoggedOut = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } }
            )
        }

        composable(Screen.Contacts.route) {
            val vm: ContactViewModel = viewModel(factory = SimpleViewModelFactory { ContactViewModel(repository) })
            ContactListScreen(viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Debts.route) {
            val vm: DebtViewModel = viewModel(factory = SimpleViewModelFactory { DebtViewModel(repository) })
            DebtListScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddDebt = { navController.navigate(Screen.AddDebt.route) },
                onNavigateToDetail = { id -> navController.navigate(Screen.DebtDetail.createRoute(id)) },
                onNavigateToCsvReports = { navController.navigate(Screen.CsvReports.route) }
            )
        }

        composable(Screen.AddDebt.route) {
            val vm: DebtViewModel = viewModel(factory = SimpleViewModelFactory { DebtViewModel(repository) })
            AddDebtScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToContacts = { navController.navigate(Screen.Contacts.route) }
            )
        }

        composable(
            route = Screen.DebtDetail.route,
            arguments = listOf(navArgument("debtId") { type = NavType.IntType })
        ) { backStackEntry ->
            val debtId = backStackEntry.arguments?.getInt("debtId") ?: 0
            val vm: DebtViewModel = viewModel(factory = SimpleViewModelFactory { DebtViewModel(repository) })
            DebtDetailScreen(debtId = debtId, viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.CsvReports.route) {
            val vm: CsvReportViewModel = viewModel(factory = SimpleViewModelFactory { CsvReportViewModel(repository) })
            CsvReportScreen(viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            val vm: ProfileViewModel = viewModel(factory = SimpleViewModelFactory { ProfileViewModel(authRepository) })
            ProfileScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } }
            )
        }

        composable(Screen.Admin.route) {
            val vm: AdminViewModel = viewModel(factory = SimpleViewModelFactory { AdminViewModel(repository, authRepository) })
            AdminScreen(
                viewModel = vm,
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onLoggedOut = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } }
            )
        }
    }
}