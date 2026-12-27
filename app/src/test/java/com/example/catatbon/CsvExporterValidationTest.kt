package com.example.catatbon

import com.example.catatbon.utils.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CsvExporterValidationTest {
    @Test
    fun validateCsvBaseName_acceptsCleanNameAndStripsExtension() {
        assertEquals("Tagihan_Desember", CsvExporter.validateCsvBaseName("Tagihan_Desember"))
        assertEquals("Rekap_2026", CsvExporter.validateCsvBaseName("  Rekap_2026.csv  "))
        assertEquals("Laporan_Akhir", CsvExporter.validateCsvBaseName("Laporan_Akhir.CSV"))
    }

    @Test
    fun validateCsvBaseName_rejectsBlankOrIllegalCharacters() {
        assertNull(CsvExporter.validateCsvBaseName(""))
        assertNull(CsvExporter.validateCsvBaseName("   "))
        assertNull(CsvExporter.validateCsvBaseName(".csv"))
        assertNull(CsvExporter.validateCsvBaseName("folder/nama"))
        assertNull(CsvExporter.validateCsvBaseName("folder\\nama"))
        assertNull(CsvExporter.validateCsvBaseName("nama:file?"))
    }
}