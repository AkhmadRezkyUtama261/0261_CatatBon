package com.example.catatbon.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.catatbon.data.model.DebtDto
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    private val illegalFileChars = Regex("[/\\\\:*?\"<>|]")

    fun validateCsvBaseName(rawName: String): String? {
        val trimmed = rawName.trim().removeSuffix(".csv").removeSuffix(".CSV").trim()
        if (trimmed.isBlank()) return null
        if (illegalFileChars.containsMatchIn(trimmed)) return null
        return trimmed
    }

    fun listCsvFiles(context: Context): List<File> {
        val dir = context.filesDir
        return dir.listFiles { file ->
            file.isFile && file.name.endsWith(".csv", ignoreCase = true)
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun createCsvReport(context: Context, debts: List<DebtDto>): Result<File> {
        if (debts.isEmpty()) {
            return Result.failure(IllegalStateException("Tidak ada data penghutang untuk diekspor."))
        }
        return try {
            val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
            val file = File(context.filesDir, "CatatBon_Laporan_$timestamp.csv")
            val sb = StringBuilder()
            sb.appendLine("ID,Nama Penghutang,No Telepon,Nominal Awal,Sisa Hutang,Jatuh Tempo,Status,Keterlambatan")
            for (d in debts) {
                val name = (d.contact?.name ?: "-").replace(",", " ")
                val phone = (d.contact?.phoneNumber ?: "-").replace(",", " ")
                val overdue = if (d.isOverdue) "Lewat dari batas" else "-"
                sb.appendLine("${d.id},$name,$phone,${d.initialAmount.toLong()},${d.remainingAmount.toLong()},${d.dueDate},${d.status},$overdue")
            }
            file.writeText(sb.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun readCsvRows(file: File): Result<List<List<String>>> {
        return try {
            val rows = mutableListOf<List<String>>()
            FileInputStream(file).use { fis ->
                BufferedReader(InputStreamReader(fis, Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        if (line.isNotBlank()) {
                            rows.add(line.split(","))
                        }
                        line = reader.readLine()
                    }
                }
            }
            Result.success(rows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun renameCsvFile(context: Context, oldFile: File, newNameInput: String): Result<File> {
        val validBaseName = validateCsvBaseName(newNameInput)
            ?: return Result.failure(
                IllegalArgumentException("Nama file tidak boleh kosong dan tidak boleh mengandung karakter / \\ : * ? \" < > |")
            )
        val targetFile = File(context.filesDir, "$validBaseName.csv")
        if (targetFile.absolutePath == oldFile.absolutePath) {
            return Result.success(oldFile)
        }
        if (targetFile.exists()) {
            return Result.failure(IllegalStateException("Nama file '$validBaseName.csv' sudah ada."))
        }
        return if (oldFile.renameTo(targetFile)) {
            Result.success(targetFile)
        } else {
            Result.failure(IllegalStateException("Gagal mengubah nama berkas laporan CSV."))
        }
    }

    fun deleteCsvFile(file: File): Boolean = file.exists() && file.delete()

    fun shareCsvFile(context: Context, file: File): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan CatatBon - ${file.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Bagikan Laporan CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportDebts(context: Context, debts: List<DebtDto>, shareAfterExport: Boolean = true): String {
        val created = createCsvReport(context, debts)
        return created.fold(
            onSuccess = { file ->
                if (shareAfterExport) {
                    shareCsvFile(context, file)
                }
                "Laporan CSV berhasil disimpan: ${file.name}"
            },
            onFailure = { err ->
                err.localizedMessage ?: "Gagal mengekspor CSV."
            }
        )
    }
}