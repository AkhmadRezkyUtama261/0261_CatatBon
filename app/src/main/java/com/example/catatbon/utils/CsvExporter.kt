package com.example.catatbon.utils

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.catatbon.data.model.DebtDto
import java.io.File

object CsvExporter {
    fun exportDebts(context: Context, debts: List<DebtDto>, shareAfterExport: Boolean = true): String {
        if (debts.isEmpty()) {
            return "Tidak ada data penghutang untuk diekspor."
        }
        return try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()
            val fileName = "CatatBon_Laporan_${FormatUtils.todayDateString()}.csv"
            val file = File(dir, fileName)
            val sb = StringBuilder()
            sb.appendLine("ID,Nama Penghutang,No Telepon,Nominal Awal,Sisa Hutang,Jatuh Tempo,Status,Keterlambatan")
            for (d in debts) {
                val name = (d.contact?.name ?: "-").replace(",", " ")
                val phone = (d.contact?.phoneNumber ?: "-").replace(",", " ")
                val overdue = if (d.isOverdue) "Lewat dari batas" else "-"
                sb.appendLine("${d.id},$name,$phone,${d.initialAmount.toLong()},${d.remainingAmount.toLong()},${d.dueDate},${d.status},$overdue")
            }
            file.writeText(sb.toString())

            if (shareAfterExport) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Laporan CatatBon (${FormatUtils.todayDateString()})")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Bagikan Laporan CSV").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }

            "Laporan CSV berhasil disimpan: ${file.name}"
        } catch (e: Exception) {
            "Gagal mengekspor CSV: ${e.localizedMessage}"
        }
    }
}