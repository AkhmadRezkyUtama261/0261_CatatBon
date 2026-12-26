package com.example.catatbon.ui.debts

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.catatbon.data.model.PaymentDto
import com.example.catatbon.ui.components.ConfirmDeleteDialog
import com.example.catatbon.ui.components.DebtStatusBadge
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.ui.components.ErrorView
import com.example.catatbon.ui.components.LoadingView
import com.example.catatbon.ui.components.OverdueBadge
import com.example.catatbon.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtDetailScreen(debtId: Int, viewModel: DebtViewModel, onNavigateBack: () -> Unit) {
    val uiState by viewModel.detailState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPayDialog by remember { mutableStateOf(false) }
    var showDeleteDebtDialog by remember { mutableStateOf(false) }
    var deletingPayment by remember { mutableStateOf<PaymentDto?>(null) }

    LaunchedEffect(debtId) { viewModel.loadDebtDetail(debtId) }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearDetailFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Penghutang", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDebtDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Hutang", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingView(Modifier.padding(innerPadding))
            !uiState.errorMessage.isNullOrBlank() -> ErrorView(uiState.errorMessage!!, { viewModel.loadDebtDetail(debtId) }, Modifier.padding(innerPadding))
            uiState.debt != null -> {
                val debt = uiState.debt!!
                val payments = debt.payments.orEmpty()
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(debt.contact?.name ?: "Penghutang", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    DebtStatusBadge(debt.status)
                                }
                                Text("Telepon: ${debt.contact?.phoneNumber ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                                Text("Alamat: ${debt.contact?.address ?: "-"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Hutang Awal: ${FormatUtils.formatRupiah(debt.initialAmount)}", style = MaterialTheme.typography.bodyMedium)
                                Text("Sisa Hutang: ${FormatUtils.formatRupiah(debt.remainingAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Jatuh Tempo: ${debt.dueDate}", style = MaterialTheme.typography.bodySmall)
                                if (debt.isOverdue) OverdueBadge(debt.overdueLabel ?: "Lewat dari batas")
                            }
                        }
                    }

                    if (debt.status != "LUNAS" && debt.remainingAmount > 0) {
                        item {
                            Button(onClick = { showPayDialog = true }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                                Icon(Icons.Default.Payments, contentDescription = null)
                                Spacer(modifier = Modifier.padding(4.dp))
                                Text("Hutang Dibayar (Catat Cicilan)")
                            }
                        }
                    }

                    item { Text("Riwayat Pembayaran Cicilan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

                    if (payments.isEmpty()) {
                        item { EmptyStateView("Belum ada pembayaran", "Tekan tombol 'Hutang Dibayar' untuk mencatat cicilan.") }
                    } else {
                        items(payments, key = { it.id }) { payment ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(FormatUtils.formatRupiah(payment.amountPaid), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Tanggal: ${payment.paymentDate}", style = MaterialTheme.typography.bodySmall)
                                        if (!payment.notes.isNullOrBlank()) {
                                            Text("Catatan: ${payment.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { deletingPayment = payment }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus Cicilan", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPayDialog && uiState.debt != null) {
        PaymentDialog(
            maxRemaining = uiState.debt!!.remainingAmount,
            onDismiss = { showPayDialog = false },
            onSubmit = { amount, date, notes -> viewModel.payDebt(debtId, amount, date, notes) { showPayDialog = false } }
        )
    }

    if (showDeleteDebtDialog) {
        ConfirmDeleteDialog(
            title = "Hapus Catatan Hutang",
            message = "Yakin ingin menghapus catatan hutang ini beserta seluruh riwayat cicilannya?",
            onConfirm = { showDeleteDebtDialog = false; viewModel.deleteDebt(debtId) { onNavigateBack() } },
            onDismiss = { showDeleteDebtDialog = false }
        )
    }

    deletingPayment?.let { payment ->
        ConfirmDeleteDialog(
            title = "Hapus Pembayaran",
            message = "Hapus cicilan sebesar ${FormatUtils.formatRupiah(payment.amountPaid)}? Sisa hutang akan dihitung ulang otomatis.",
            onConfirm = { viewModel.deletePayment(debtId, payment.id); deletingPayment = null },
            onDismiss = { deletingPayment = null }
        )
    }
}

@Composable
private fun PaymentDialog(maxRemaining: Double, onDismiss: () -> Unit, onSubmit: (Double, String, String?) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(FormatUtils.todayDateString()) }
    var notesText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hutang Dibayar", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sisa hutang saat ini: ${FormatUtils.formatRupiah(maxRemaining)}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; localError = null }, label = { Text("Nominal Dibayar (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Tanggal Bayar (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notesText, onValueChange = { notesText = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (!localError.isNullOrBlank()) Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toDoubleOrNull()
                when {
                    amount == null || amount <= 0 -> localError = "Nominal harus lebih dari 0."
                    amount > maxRemaining -> localError = "Nominal melebihi sisa hutang."
                    else -> onSubmit(amount, dateText.trim(), notesText.trim().ifBlank { null })
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
