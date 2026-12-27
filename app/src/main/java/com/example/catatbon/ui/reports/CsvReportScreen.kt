package com.example.catatbon.ui.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catatbon.ui.components.ConfirmDeleteDialog
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.ui.theme.GreenPaid
import com.example.catatbon.ui.theme.RedOverdue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvReportScreen(
    viewModel: CsvReportViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var renamingFile by remember { mutableStateOf<File?>(null) }
    var deletingFile by remember { mutableStateOf<File?>(null) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

    LaunchedEffect(Unit) {
        viewModel.loadFiles(context)
    }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan CSV", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (uiState.isErrorFeedback) RedOverdue else GreenPaid
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { viewModel.exportNewReport(context) },
                enabled = !uiState.isExporting,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (uiState.isExporting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor Laporan Baru (.CSV)")
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.updateSearch(it) },
                label = { Text("Cari nama berkas laporan CSV...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val files = uiState.filteredFiles
            if (files.isEmpty()) {
                EmptyStateView(
                    title = "Belum ada arsip laporan CSV",
                    subtitle = if (uiState.searchQuery.isBlank()) {
                        "Tekan 'Ekspor Laporan Baru (.CSV)' untuk menyimpan rekap penghutang ke penyimpanan lokal."
                    } else {
                        "Tidak ada berkas laporan yang cocok dengan pencarian Anda."
                    }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(files, key = { it.absolutePath }) { file ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.previewFile(file) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${dateFormatter.format(Date(file.lastModified()))} • ${file.length()} byte",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.shareFile(context, file) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Bagikan")
                                }
                                IconButton(onClick = { renamingFile = file }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah Nama")
                                }
                                IconButton(onClick = { deletingFile = file }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (uiState.previewFileName != null) {
        CsvPreviewDialog(
            fileName = uiState.previewFileName!!,
            rows = uiState.previewRows,
            onDismiss = { viewModel.dismissPreview() }
        )
    }

    renamingFile?.let { file ->
        RenameCsvDialog(
            currentFile = file,
            onDismiss = { renamingFile = null },
            onSave = { newName ->
                viewModel.renameFile(context, file, newName) { renamingFile = null }
            }
        )
    }

    deletingFile?.let { file ->
        ConfirmDeleteDialog(
            title = "Hapus Laporan CSV",
            message = "Yakin ingin menghapus berkas '${file.name}' dari penyimpanan lokal?",
            onConfirm = {
                viewModel.deleteFile(context, file)
                deletingFile = null
            },
            onDismiss = { deletingFile = null }
        )
    }
}

@Composable
private fun CsvPreviewDialog(
    fileName: String,
    rows: List<List<String>>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            if (rows.isEmpty()) {
                Text("Berkas CSV kosong.")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rows.forEachIndexed { index, cols ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            cols.forEach { cell ->
                                Text(
                                    text = cell,
                                    style = if (index == 0) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
                                    fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.width(120.dp)
                                )
                            }
                        }
                        if (index == 0) HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun RenameCsvDialog(
    currentFile: File,
    onDismiss: () -> Unit,
    onSave: (String) -> String?
) {
    val initialBase = currentFile.name.removeSuffix(".csv").removeSuffix(".CSV")
    var nameInput by remember { mutableStateOf(initialBase) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Nama Arsip CSV", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        errorText = null
                    },
                    label = { Text("Nama File Baru (tanpa .csv)") },
                    isError = !errorText.isNullOrBlank(),
                    supportingText = {
                        if (!errorText.isNullOrBlank()) {
                            Text(errorText!!, color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Akan disimpan sebagai ${nameInput.trim()}.csv")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val err = onSave(nameInput)
                if (err != null) {
                    errorText = err
                }
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}