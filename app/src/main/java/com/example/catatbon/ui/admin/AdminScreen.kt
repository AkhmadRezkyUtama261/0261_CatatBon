package com.example.catatbon.ui.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.catatbon.data.model.UserDto
import com.example.catatbon.ui.components.ConfirmDeleteDialog
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.ui.components.ErrorView
import com.example.catatbon.ui.components.LoadingView
import com.example.catatbon.ui.components.StatusBadge
import com.example.catatbon.ui.theme.AmberContainer
import com.example.catatbon.ui.theme.AmberWarning
import com.example.catatbon.ui.theme.GreenPaid
import com.example.catatbon.ui.theme.GreenPaidContainer
import com.example.catatbon.ui.theme.RedContainer
import com.example.catatbon.ui.theme.RedOverdue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(viewModel: AdminViewModel, onLoggedOut: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadUsers() }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Admin CatatBon", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.loadUsers() }) { Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang") }
                    IconButton(onClick = { viewModel.logout(onLoggedOut) }) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Keluar") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengguna")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.loadUsers(search = it) },
                label = { Text("Cari nama atau email pengguna...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "Semua", "PENDING" to "Pending", "ACTIVE" to "Aktif", "FROZEN" to "Dibekukan").forEach { (key, label) ->
                    FilterChip(selected = uiState.selectedStatus == key, onClick = { viewModel.loadUsers(status = key) }, label = { Text(label) })
                }
            }
            when {
                uiState.isLoading -> LoadingView()
                !uiState.errorMessage.isNullOrBlank() -> ErrorView(uiState.errorMessage!!, { viewModel.loadUsers() })
                uiState.users.isEmpty() -> EmptyStateView("Tidak ada pengguna ditemukan", "Coba ubah filter atau kata kunci pencarian.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(uiState.users, key = { it.id }) { user ->
                        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${user.name} (${user.role})", fontWeight = FontWeight.Bold)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    when (user.status) {
                                        "ACTIVE" -> StatusBadge("ACTIVE", GreenPaidContainer, GreenPaid)
                                        "FROZEN" -> StatusBadge("FROZEN", RedContainer, RedOverdue)
                                        else -> StatusBadge("PENDING", AmberContainer, AmberWarning)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (user.status == "PENDING") {
                                        Button(onClick = { viewModel.verifyUser(user.id) }) { Text("Verifikasi") }
                                    }
                                    if (user.status == "ACTIVE") {
                                        OutlinedButton(onClick = { viewModel.freezeUser(user.id) }) { Text("Bekukan") }
                                    }
                                    if (user.status == "FROZEN") {
                                        Button(onClick = { viewModel.activateUser(user.id) }) { Text("Aktifkan") }
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(onClick = { deletingUser = user }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus Akun", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showCreateDialog) {
        AdminCreateUserDialog(
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { name, email, password, role, status ->
                viewModel.createUser(name, email, password, role, status) { showCreateDialog = false }
            }
        )
    }

    deletingUser?.let { user ->
        ConfirmDeleteDialog(
            title = "Hapus Akun Pengguna",
            message = "Yakin ingin menghapus akun ${user.name} (${user.email})?",
            onConfirm = { viewModel.deleteUser(user.id); deletingUser = null },
            onDismiss = { deletingUser = null }
        )
    }
}

@Composable
private fun AdminCreateUserDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("USER") }
    var status by remember { mutableStateOf("ACTIVE") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Akun Pengguna", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it; localError = null }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it; localError = null }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it; localError = null }, label = { Text("Password (min. 6 karakter)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Role:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = role == "USER", onClick = { role = "USER" }, label = { Text("USER") })
                    FilterChip(selected = role == "ADMIN", onClick = { role = "ADMIN" }, label = { Text("ADMIN") })
                }
                Text("Status Awal:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = status == "ACTIVE", onClick = { status = "ACTIVE" }, label = { Text("ACTIVE") })
                    FilterChip(selected = status == "PENDING", onClick = { status = "PENDING" }, label = { Text("PENDING") })
                }
                if (!localError.isNullOrBlank()) {
                    Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    when {
                        name.isBlank() || email.isBlank() -> localError = "Nama dan email wajib diisi."
                        password.length < 6 -> localError = "Password minimal 6 karakter."
                        else -> onSubmit(name, email, password, role, status)
                    }
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Buat Akun") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") } }
    )
}