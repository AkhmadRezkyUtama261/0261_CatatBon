package com.example.catatbon.ui.debts

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.catatbon.data.model.ContactDto
import com.example.catatbon.ui.components.DatePickerField
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDebtScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToContacts: () -> Unit = {}
) {
    val contacts by viewModel.contacts.collectAsState()
    val listState by viewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchContact by remember { mutableStateOf("") }
    var selectedContact by remember { mutableStateOf<ContactDto?>(null) }
    var nominalText by remember { mutableStateOf("") }
    var dueDateText by remember { mutableStateOf(FormatUtils.todayDateString()) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.loadContactsForPicker() }
    LaunchedEffect(listState.feedbackMessage) {
        listState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearListFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Penghutang", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("1. Pilih Kontak Penghutang", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = searchContact,
                onValueChange = { searchContact = it; viewModel.loadContactsForPicker(it) },
                label = { Text("Cari kontak...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (contacts.isEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyStateView("Kontak belum tersedia", "Tambahkan kontak terlebih dahulu sebelum mencatat hutang.")
                    OutlinedButton(onClick = onNavigateToContacts) { Text("Buka Halaman Kontak") }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(contacts, key = { it.id }) { contact ->
                        val isSelected = selectedContact?.id == contact.id
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedContact = contact; localError = null },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(contact.name, fontWeight = FontWeight.Bold)
                                    Text(contact.phoneNumber, style = MaterialTheme.typography.bodySmall)
                                }
                                if (isSelected) Icon(Icons.Default.Check, contentDescription = "Dipilih", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            Text("2. Detail Nominal & Jatuh Tempo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = nominalText,
                onValueChange = { nominalText = it.filter { ch -> ch.isDigit() }; localError = null },
                label = { Text("Nominal Hutang (Rp)") },
                supportingText = {
                    nominalText.toDoubleOrNull()?.let { Text("Terbaca: ${FormatUtils.formatRupiah(it)}") }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(value = dueDateText, onValueChange = { dueDateText = it; localError = null }, label = "Tanggal Pelunasan (YYYY-MM-DD)", modifier = Modifier.fillMaxWidth())

            if (!localError.isNullOrBlank()) {
                Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    enabled = !listState.isSubmitting,
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Batal") }
                Button(
                    enabled = !listState.isSubmitting,
                    onClick = {
                        val contact = selectedContact
                        val nominal = nominalText.toDoubleOrNull()
                        val date = dueDateText.trim()
                        when {
                            contact == null -> localError = "Silakan pilih kontak penghutang terlebih dahulu."
                            nominal == null || nominal <= 0 -> localError = "Nominal hutang harus lebih dari 0."
                            !FormatUtils.isValidDateFormat(date) -> localError = "Format tanggal harus YYYY-MM-DD."
                            else -> viewModel.createDebt(contact.id, nominal, date) { onNavigateBack() }
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    if (listState.isSubmitting) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("Submit")
                    }
                }
            }
        }
    }
}