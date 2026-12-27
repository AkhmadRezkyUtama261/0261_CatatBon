package com.example.catatbon

import com.example.catatbon.utils.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {
    @Test
    fun formatRupiah_formatsPositiveAmount() {
        val result = FormatUtils.formatRupiah(150000.0)
        assertTrue(result.contains("150"))
        assertTrue(result.startsWith("Rp"))
    }

    @Test
    fun millisToDateString_formatsUtcMidnightCorrectly() {
        // 2026-12-27T00:00:00Z = 1798329600000L
        assertEquals("2026-12-27", FormatUtils.millisToDateString(1798329600000L))
    }

    @Test
    fun isValidDateFormat_acceptsValidAndRejectsInvalidDates() {
        assertTrue(FormatUtils.isValidDateFormat("2026-12-31"))
        assertFalse(FormatUtils.isValidDateFormat("2026-02-30"))
        assertFalse(FormatUtils.isValidDateFormat("31-12-2026"))
        assertFalse(FormatUtils.isValidDateFormat(""))
    }
}