package com.example.catatbon.ui.debts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.catatbon.data.model.DebtDto
import com.example.catatbon.ui.components.ConfirmDeleteDialog
import com.example.catatbon.ui.components.DatePickerField
import com.example.catatbon.ui.components.DebtStatusBadge
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.ui.components.ErrorView
import com.example.catatbon.ui.components.LoadingView
import com.example.catatbon.ui.components.OverdueBadge
import com.example.catatbon.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtListScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddDebt: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCsvReports: () -> Unit = {}
) {
    val uiState by viewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var editingDebt by remember { mutableStateOf<DebtDto?>(null) }
    var deletingDebt by remember { mutableStateOf<DebtDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadDebts() }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearListFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Penghutang", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToCsvReports) {
                        Icon(Icons.Default.Description, contentDescription = "Laporan CSV")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddDebt) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Penghutang")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.loadDebts(search = it) },
                label = { Text("Cari nama penghutang...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "Semua", "BELUM_LUNAS" to "Belum Lunas", "OVERDUE" to "Lewat Batas", "LUNAS" to "Lunas").forEach { (key, label) ->
                    FilterChip(selected = uiState.selectedFilter == key, onClick = { viewModel.loadDebts(filter = key) }, label = { Text(label) })
                }
            }
            when {
                uiState.isLoading -> LoadingView()
                !uiState.errorMessage.isNullOrBlank() -> ErrorView(uiState.errorMessage!!, { viewModel.loadDebts() })
                uiState.debts.isEmpty() -> EmptyStateView(
                    if (uiState.searchQuery.isBlank()) "Belum ada catatan penghutang" else "Data penghutang tidak ditemukan",
                    "Tekan tombol + untuk mencatat hutang baru."
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(uiState.debts, key = { it.id }) { debt ->
                        var menuExpanded by remember { mutableStateOf(false) }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onNavigateToDetail(debt.id) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        debt.contact?.name ?: "Kontak #${debt.contactId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DebtStatusBadge(debt.status)
                                    Box {
                                        IconButton(onClick = { menuExpanded = true }) {
                                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                                        }
                                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                            DropdownMenuItem(
                                                text = { Text("Edit Hutang") },
                                                onClick = { menuExpanded = false; editingDebt = debt }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Hapus Hutang", color = MaterialTheme.colorScheme.error) },
                                                onClick = { menuExpanded = false; deletingDebt = debt }
                                            )
                                        }
                                    }
                                }
                                Text("Sisa: ${FormatUtils.formatRupiah(debt.remainingAmount)} (Awal: ${FormatUtils.formatRupiah(debt.initialAmount)})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                Text("Jatuh Tempo: ${debt.dueDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (debt.isOverdue) {
                                    OverdueBadge(debt.overdueLabel ?: "${debt.contact?.name ?: "Penghutang"} lewat dari batas")
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    editingDebt?.let { debt ->
        ListEditDebtDialog(
            debt = debt,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { editingDebt = null },
            onSubmit = { amount, dueDate ->
                viewModel.updateDebtFromList(debt.id, amount, dueDate) { editingDebt = null }
            }
        )
    }

    deletingDebt?.let { debt ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Hutang",
            message = "Yakin ingin menghapus hutang milik ${debt.contact?.name ?: "penghutang ini"} beserta riwayat cicilannya?",
            onConfirm = {
                viewModel.deleteDebtFromList(debt.id)
                deletingDebt = null
            },
            onDismiss = { deletingDebt = null }
        )
    }
}

@Composable
private fun ListEditDebtDialog(
    debt: DebtDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf(debt.initialAmount.toLong().toString()) }
    var dueDateText by remember { mutableStateOf(debt.dueDate) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Data Hutang", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; localError = null },
                    label = { Text("Nominal Hutang Awal (Rp)") },
                    supportingText = { amountText.toDoubleOrNull()?.let { Text("Terbaca: ${FormatUtils.formatRupiah(it)}") } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DatePickerField(value = dueDateText, onValueChange = { dueDateText = it; localError = null }, label = "Tanggal Jatuh Tempo (YYYY-MM-DD)", modifier = Modifier.fillMaxWidth())
                if (!localError.isNullOrBlank()) Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    val date = dueDateText.trim()
                    when {
                        amount == null || amount <= 0 -> localError = "Nominal hutang awal harus lebih dari 0."
                        !FormatUtils.isValidDateFormat(date) -> localError = "Format tanggal harus YYYY-MM-DD."
                        else -> onSubmit(amount, date)
                    }
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") } }
    )
}