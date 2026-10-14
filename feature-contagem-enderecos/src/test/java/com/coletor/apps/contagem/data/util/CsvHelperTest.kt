package com.coletor.apps.contagem.data.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvHelperTest {
    private fun parse(csv: String) = CsvHelper.parseCsv(csv.byteInputStream())
        .listaEnderecos.associate { it.codigoBarras to it.descricaoEndereco }

    @Test fun ordemPadrao() =
        assertEquals(mapOf("123" to "Rua A 01"), parse("codigo_barras;descricao_endereco\n123;Rua A 01\n"))

    @Test fun ordemInvertidaComCabecalho() =
        assertEquals(mapOf("123" to "Rua A 01"), parse("Descrição;Código de Barras\nRua A 01;123\n"))

    @Test fun cabecalhoComBom() =
        assertEquals(mapOf("123" to "Rua A 01"), parse("\uFEFFdescricao_endereco;codigo_barras\nRua A 01;123\n"))

    @Test fun ordemInvertidaSemCabecalho() =
        assertEquals(mapOf("123" to "Rua A 01", "456" to "Rua B 02"), parse("Rua A 01;123\nRua B 02;456\n"))

    @Test fun semCabecalhoOrdemPadrao() =
        assertEquals(mapOf("123" to "Rua A 01"), parse("123;Rua A 01\n"))
}

class XlsImportTest {
    @Test fun planilhaEnderecamentoWinThor() {
        val out = java.io.ByteArrayOutputStream()
        val wb = jxl.Workbook.createWorkbook(out)
        val sheet = wb.createSheet("8013", 0)
        listOf("CODIGO_ENDERECO", "DEPOSITO", "RUA", "PREDIO", "NIVEL", "EAN", "APTO", "DESCRICAO")
            .forEachIndexed { c, h -> sheet.addCell(jxl.write.Label(c, 0, h)) }
        val linhas = listOf(
            listOf(10026.0, 1.0, 1.0, 1.0, 0.0, 7896006207665.0, 101.0, "TROMETAMOL"),
            listOf(10262.0, 1.0, 1.0, 1.0, 0.0, 7899547511093.0, 103.0, "METFORMINA"),
            listOf(10262.0, 1.0, 1.0, 1.0, 0.0, 7899547511093.0, 103.0, "METFORMINA")
        )
        linhas.forEachIndexed { r, linha ->
            linha.forEachIndexed { c, v ->
                sheet.addCell(if (v is Double) jxl.write.Number(c, r + 1, v) else jxl.write.Label(c, r + 1, v as String))
            }
        }
        wb.write(); wb.close()

        val result = CsvHelper.parseCsv(out.toByteArray().inputStream())
        assertEquals(
            mapOf(
                "10026" to "Dep. 1 - Rua 1 - Prédio 1 - Nível 0 - Apto 101",
                "10262" to "Dep. 1 - Rua 1 - Prédio 1 - Nível 0 - Apto 103"
            ),
            result.listaEnderecos.associate { it.codigoBarras to it.descricaoEndereco }
        )
    }
}
