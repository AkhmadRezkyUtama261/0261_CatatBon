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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.catatbon.data.model.DebtDto
import com.example.catatbon.data.model.PaymentDto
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
fun DebtDetailScreen(debtId: Int, viewModel: DebtViewModel, onNavigateBack: () -> Unit) {
    val uiState by viewModel.detailState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPayDialog by remember { mutableStateOf(false) }
    var showEditDebtDialog by remember { mutableStateOf(false) }
    var showDeleteDebtDialog by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<PaymentDto?>(null) }
    var deletingPayment by remember { mutableStateOf<PaymentDto?>(null) }
    var paymentSearch by remember { mutableStateOf("") }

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
                    if (uiState.debt != null) {
                        IconButton(onClick = { showEditDebtDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Hutang")
                        }
                        IconButton(onClick = { showDeleteDebtDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Hutang", tint = MaterialTheme.colorScheme.error)
                        }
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
                val paidAmount = (debt.initialAmount - debt.remainingAmount).coerceAtLeast(0.0)
                val progress = if (debt.initialAmount > 0) (paidAmount / debt.initialAmount).toFloat().coerceIn(0f, 1f) else 0f
                val progressPct = (progress * 100).toInt()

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
                                Text("Sudah Dibayar: ${FormatUtils.formatRupiah(paidAmount)}", style = MaterialTheme.typography.bodyMedium)
                                Text("Sisa Hutang: ${FormatUtils.formatRupiah(debt.remainingAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Progres Pelunasan", style = MaterialTheme.typography.labelSmall)
                                    Text("$progressPct%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                )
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

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Riwayat Pembayaran Cicilan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (payments.isNotEmpty()) {
                                OutlinedTextField(
                                    value = paymentSearch,
                                    onValueChange = { paymentSearch = it },
                                    label = { Text("Cari riwayat cicilan (catatan / tanggal / nominal)...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    val filteredPayments = if (paymentSearch.isBlank()) {
                        payments
                    } else {
                        val q = paymentSearch.trim().lowercase()
                        payments.filter {
                            (it.notes ?: "").lowercase().contains(q) ||
                                it.paymentDate.contains(q) ||
                                it.amountPaid.toLong().toString().contains(q)
                        }
                    }

                    if (filteredPayments.isEmpty()) {
                        item {
                            EmptyStateView(
                                "Belum ada riwayat pembayaran cicilan",
                                if (paymentSearch.isBlank()) "Tekan tombol 'Hutang Dibayar' untuk mencatat cicilan." else "Tidak ada cicilan yang cocok dengan pencarian Anda."
                            )
                        }
                    } else {
                        items(filteredPayments, key = { it.id }) { payment ->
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
                                    Row {
                                        IconButton(onClick = { editingPayment = payment }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Cicilan")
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
    }

    if (showPayDialog && uiState.debt != null) {
        PaymentFormDialog(
            title = "Hutang Dibayar",
            subtitle = "Sisa hutang saat ini: ${FormatUtils.formatRupiah(uiState.debt!!.remainingAmount)}",
            initialAmount = "",
            initialDate = FormatUtils.todayDateString(),
            initialNotes = "",
            maxAllowedAmount = uiState.debt!!.remainingAmount,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showPayDialog = false },
            onSubmit = { amount, date, notes -> viewModel.payDebt(debtId, amount, date, notes) { showPayDialog = false } }
        )
    }

    editingPayment?.let { payment ->
        val debt = uiState.debt
        val maxEditable = if (debt != null) debt.remainingAmount + payment.amountPaid else payment.amountPaid
        PaymentFormDialog(
            title = "Edit Pembayaran Cicilan",
            subtitle = "Maksimal nominal yang dapat diinput: ${FormatUtils.formatRupiah(maxEditable)}",
            initialAmount = payment.amountPaid.toLong().toString(),
            initialDate = payment.paymentDate,
            initialNotes = payment.notes ?: "",
            maxAllowedAmount = maxEditable,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { editingPayment = null },
            onSubmit = { amount, date, notes ->
                viewModel.updatePayment(debtId, payment.id, amount, date, notes) { editingPayment = null }
            }
        )
    }

    if (showEditDebtDialog && uiState.debt != null) {
        EditDebtDialog(
            debt = uiState.debt!!,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showEditDebtDialog = false },
            onSubmit = { newAmount, newDueDate ->
                viewModel.updateDebt(debtId, newAmount, newDueDate) { showEditDebtDialog = false }
            }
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
private fun EditDebtDialog(debt: DebtDto, isSubmitting: Boolean, onDismiss: () -> Unit, onSubmit: (Double, String) -> Unit) {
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
                    supportingText = {
                        amountText.toDoubleOrNull()?.let { Text("Terbaca: ${FormatUtils.formatRupiah(it)}") }
                    },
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

@Composable
private fun PaymentFormDialog(
    title: String,
    subtitle: String,
    initialAmount: String,
    initialDate: String,
    initialNotes: String,
    maxAllowedAmount: Double,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Double, String, String?) -> Unit
) {
    var amountText by remember { mutableStateOf(initialAmount) }
    var dateText by remember { mutableStateOf(initialDate) }
    var notesText by remember { mutableStateOf(initialNotes) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; localError = null },
                    label = { Text("Nominal Dibayar (Rp)") },
                    supportingText = {
                        amountText.toDoubleOrNull()?.let { Text("Terbaca: ${FormatUtils.formatRupiah(it)}") }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DatePickerField(value = dateText, onValueChange = { dateText = it; localError = null }, label = "Tanggal Bayar (YYYY-MM-DD)", modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notesText, onValueChange = { notesText = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (!localError.isNullOrBlank()) Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    val date = dateText.trim()
                    when {
                        amount == null || amount <= 0 -> localError = "Nominal harus lebih dari 0."
                        amount > maxAllowedAmount -> localError = "Nominal melebihi batas sisa hutang."
                        !FormatUtils.isValidDateFormat(date) -> localError = "Format tanggal harus YYYY-MM-DD."
                        else -> onSubmit(amount, date, notesText.trim().ifBlank { null })
                    }
                }
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") } }
    )
}