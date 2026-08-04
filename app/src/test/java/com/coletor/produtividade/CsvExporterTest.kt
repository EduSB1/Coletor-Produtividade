package com.coletor.produtividade

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExporterTest {

    @Test
    fun `escapa separador aspas e quebra de linha`() {
        assertEquals("\"A;\"\"B\"\"\nC\"", CsvExporter.protegerCampo("A;\"B\"\nC"))
    }

    @Test
    fun `neutraliza formulas de planilha`() {
        assertEquals("\"'=HYPERLINK(\"\"x\"\")\"", CsvExporter.protegerCampo("=HYPERLINK(\"x\")"))
        assertEquals("\"'+1\"", CsvExporter.protegerCampo("+1"))
        assertEquals("\"'-1\"", CsvExporter.protegerCampo("-1"))
        assertEquals("\"'@SUM(A1)\"", CsvExporter.protegerCampo("@SUM(A1)"))
    }

    @Test
    fun `preserva codigo comum`() {
        assertEquals("\"7891234567890\"", CsvExporter.protegerCampo("7891234567890"))
    }
}
