package com.example.catatbon.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {
    private val indonesiaLocale: Locale = Locale.forLanguageTag("id-ID")
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private val rupiahFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
            maximumFractionDigits = 0
        }

    fun formatRupiah(amount: Double): String {
        return rupiahFormat.format(amount).replace("Rp", "Rp ")
    }

    fun todayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun millisToDateString(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(millis))
    }

    fun isValidDateFormat(value: String): Boolean {
        if (!dateRegex.matches(value)) return false
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        return try {
            sdf.parse(value) != null
        } catch (_: Exception) {
            false
        }
    }
}