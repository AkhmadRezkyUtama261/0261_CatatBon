package com.example.catatbon.ui.reports

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatbon.data.repository.CatatBonRepository
import com.example.catatbon.data.repository.Resource
import com.example.catatbon.utils.CsvExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

data class CsvReportUiState(
    val isLoading: Boolean = false,
    val isExporting: Boolean = false,
    val allFiles: List<File> = emptyList(),
    val searchQuery: String = "",
    val previewFileName: String? = null,
    val previewRows: List<List<String>> = emptyList(),
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false
) {
    val filteredFiles: List<File>
        get() = if (searchQuery.isBlank()) allFiles else allFiles.filter {
            it.name.contains(searchQuery.trim(), ignoreCase = true)
        }
}

class CsvReportViewModel(private val repository: CatatBonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CsvReportUiState())
    val uiState: StateFlow<CsvReportUiState> = _uiState.asStateFlow()

    fun loadFiles(context: Context) {
        val files = CsvExporter.listCsvFiles(context)
        _uiState.value = _uiState.value.copy(allFiles = files)
    }

    fun updateSearch(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun exportNewReport(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true)
            when (val result = repository.getDebts()) {
                is Resource.Success -> {
                    val created = CsvExporter.createCsvReport(context, result.data)
                    created.fold(
                        onSuccess = { file ->
                            _uiState.value = _uiState.value.copy(
                                isExporting = false,
                                allFiles = CsvExporter.listCsvFiles(context),
                                feedbackMessage = "Berhasil mengekspor laporan: ${file.name}",
                                isErrorFeedback = false
                            )
                        },
                        onFailure = { err ->
                            _uiState.value = _uiState.value.copy(
                                isExporting = false,
                                feedbackMessage = err.localizedMessage ?: "Gagal mengekspor laporan CSV.",
                                isErrorFeedback = true
                            )
                        }
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isExporting = false,
                        feedbackMessage = result.message,
                        isErrorFeedback = true
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun previewFile(file: File) {
        CsvExporter.readCsvRows(file).fold(
            onSuccess = { rows ->
                _uiState.value = _uiState.value.copy(
                    previewFileName = file.name,
                    previewRows = rows
                )
            },
            onFailure = { err ->
                _uiState.value = _uiState.value.copy(
                    feedbackMessage = "Gagal membaca file: ${err.localizedMessage}",
                    isErrorFeedback = true
                )
            }
        )
    }

    fun dismissPreview() {
        _uiState.value = _uiState.value.copy(previewFileName = null, previewRows = emptyList())
    }

    fun renameFile(context: Context, file: File, newName: String, onSuccess: () -> Unit): String? {
        val result = CsvExporter.renameCsvFile(context, file, newName)
        return result.fold(
            onSuccess = { renamed ->
                _uiState.value = _uiState.value.copy(
                    allFiles = CsvExporter.listCsvFiles(context),
                    feedbackMessage = "Nama berkas berhasil diubah menjadi ${renamed.name}",
                    isErrorFeedback = false
                )
                onSuccess()
                null
            },
            onFailure = { err ->
                err.localizedMessage ?: "Gagal mengubah nama berkas."
            }
        )
    }

    fun deleteFile(context: Context, file: File) {
        val deleted = CsvExporter.deleteCsvFile(file)
        _uiState.value = _uiState.value.copy(
            allFiles = CsvExporter.listCsvFiles(context),
            feedbackMessage = if (deleted) "Berkas ${file.name} berhasil dihapus." else "Gagal menghapus berkas.",
            isErrorFeedback = !deleted
        )
    }

    fun shareFile(context: Context, file: File) {
        CsvExporter.shareCsvFile(context, file).onFailure { err ->
            _uiState.value = _uiState.value.copy(
                feedbackMessage = "Gagal membagikan berkas: ${err.localizedMessage}",
                isErrorFeedback = true
            )
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }
}