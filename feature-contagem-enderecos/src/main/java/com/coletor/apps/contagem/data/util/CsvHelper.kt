package com.coletor.apps.contagem.data.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.coletor.apps.contagem.domain.model.Contagem
import com.coletor.apps.contagem.domain.model.Endereco
import jxl.Cell
import jxl.NumberCell
import jxl.Workbook
import jxl.WorkbookSettings
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CsvImportResult(
    val totalProcessados: Int,
    val novosInseridos: Int,
    val atualizados: Int,
    val errosLinha: Int,
    val listaEnderecos: List<Endereco>
)

object CsvHelper {

    private val ASSINATURA_OLE2 = byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte())

    /**
     * Importa endereços de um arquivo CSV ou de uma planilha Excel 97-2003 (.xls).
     * O formato é identificado pelo conteúdo, não pela extensão.
     */
    fun parseCsv(inputStream: InputStream): CsvImportResult {
        val stream = BufferedInputStream(inputStream)
        val assinatura = ByteArray(4)
        stream.mark(assinatura.size)
        val lidos = stream.read(assinatura)
        stream.reset()

        val linhas = when {
            lidos == 4 && assinatura.contentEquals(ASSINATURA_OLE2) -> lerLinhasXls(stream)
            lidos >= 2 && assinatura[0] == 'P'.code.toByte() && assinatura[1] == 'K'.code.toByte() ->
                throw IllegalArgumentException("Arquivo .xlsx não é suportado. Salve a planilha como .xls ou .csv.")
            else -> lerLinhasCsv(stream)
        }
        return processarLinhas(linhas)
    }

    private fun lerLinhasCsv(inputStream: InputStream): Iterator<List<String>> {
        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
        val linesIterator = reader.lineSequence().iterator()
        if (!linesIterator.hasNext()) return emptyList<List<String>>().iterator()

        // Detect delimiter a partir da primeira linha, sem carregar o arquivo inteiro em memória
        val firstLine = linesIterator.next().removePrefix("\uFEFF")
        val delimiter = when {
            firstLine.contains(";") -> ";"
            firstLine.contains("\t") -> "\t"
            else -> ","
        }
        return (sequenceOf(firstLine) + linesIterator.asSequence())
            .map { parseCsvLine(it.trim(), delimiter) }
            .iterator()
    }

    private fun lerLinhasXls(inputStream: InputStream): Iterator<List<String>> {
        val settings = WorkbookSettings().apply {
            setEncoding("Cp1252")
            setGCDisabled(true)
            setSuppressWarnings(true)
        }
        val workbook = Workbook.getWorkbook(inputStream, settings)
        try {
            val sheet = workbook.getSheet(0)
            return List(sheet.rows) { r -> sheet.getRow(r).map { textoCelula(it) } }.iterator()
        } finally {
            workbook.close()
        }
    }

    /** Números inteiros vêm do Excel como double (10026.0); convertidos de volta para "10026". */
    private fun textoCelula(cell: Cell): String {
        if (cell is NumberCell) {
            val valor = cell.value
            return if (valor == Math.floor(valor) && Math.abs(valor) < 1e15) valor.toLong().toString() else valor.toString()
        }
        return cell.contents ?: ""
    }

    private fun processarLinhas(linhas: Iterator<List<String>>): CsvImportResult {
        if (!linhas.hasNext()) {
            return CsvImportResult(0, 0, 0, 0, emptyList())
        }

        // As colunas são localizadas pelo nome no cabeçalho, para que a ordem na planilha não importe
        val primeiraLinha = linhas.next()
        val cabecalho = primeiraLinha.map { normalizarCabecalho(it) }
        val idxCodigoHeader = cabecalho.indexOfFirst { h -> h.contains("codigo") && h.contains("endereco") }
            .takeIf { it >= 0 }
            ?: cabecalho.indexOfFirst { h -> h.contains("codigo") || h.contains("barra") || h.contains("barcode") }
        val idxDescricaoHeader = cabecalho.indexOfFirst { h ->
            (h.contains("descr") || h.contains("nome")) && !h.contains("codigo") && !h.contains("barra")
        }.takeIf { it != idxCodigoHeader } ?: -1

        // Relatório de endereçamento do WinThor: a descrição é montada a partir da localização
        val colunasLocalizacao = listOf(
            "Dep." to cabecalho.indexOf("deposito"),
            "Rua" to cabecalho.indexOf("rua"),
            "Prédio" to cabecalho.indexOf("predio"),
            "Nível" to cabecalho.indexOf("nivel"),
            "Apto" to cabecalho.indexOfFirst { it == "apto" || it == "apartamento" }
        ).filter { (_, idx) -> idx >= 0 }
        val usaLocalizacao = idxCodigoHeader >= 0 && colunasLocalizacao.isNotEmpty()

        val hasHeader = idxCodigoHeader >= 0 || idxDescricaoHeader >= 0

        val (idxCodigo, idxDescricao) = when {
            idxCodigoHeader >= 0 && idxDescricaoHeader >= 0 -> idxCodigoHeader to idxDescricaoHeader
            idxCodigoHeader >= 0 -> idxCodigoHeader to (if (idxCodigoHeader == 0) 1 else 0)
            idxDescricaoHeader >= 0 -> (if (idxDescricaoHeader == 0) 1 else 0) to idxDescricaoHeader
            // Sem cabeçalho: se a 1ª coluna parece texto livre e a 2ª parece código, estão invertidas
            cabecalho.size >= 2 && pareceDescricao(cabecalho[0]) && !pareceDescricao(cabecalho[1]) -> 1 to 0
            else -> 0 to 1
        }

        val enderecosMap = mutableMapOf<String, String>()
        var errosCount = 0
        var totalLinesProcessed = 0

        fun processarLinha(parts: List<String>) {
            if (parts.all { it.isBlank() }) return

            totalLinesProcessed++
            val codigo = parts.getOrElse(idxCodigo) { "" }.trim()
            if (codigo.isEmpty()) {
                errosCount++
                return
            }
            val descricao = if (usaLocalizacao) {
                colunasLocalizacao
                    .mapNotNull { (rotulo, idx) -> parts.getOrNull(idx)?.trim()?.takeIf { it.isNotEmpty() }?.let { "$rotulo $it" } }
                    .joinToString(" - ")
            } else {
                parts.getOrElse(idxDescricao) { "" }.trim()
            }
            enderecosMap[codigo] = descricao.ifEmpty { "Endereço $codigo" }
        }

        if (!hasHeader) {
            processarLinha(primeiraLinha)
        }
        while (linhas.hasNext()) {
            processarLinha(linhas.next())
        }

        val timestamp = System.currentTimeMillis()
        val listaResult = enderecosMap.map { (codigo, descricao) ->
            Endereco(
                codigoBarras = codigo,
                descricaoEndereco = descricao,
                dataImportacao = timestamp
            )
        }

        return CsvImportResult(
            totalProcessados = totalLinesProcessed,
            novosInseridos = listaResult.size,
            atualizados = 0, // recalculado pelo ImportViewModel, que sabe quais códigos já existem na base
            errosLinha = errosCount,
            listaEnderecos = listaResult
        )
    }

    private fun normalizarCabecalho(valor: String): String =
        Normalizer.normalize(valor.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")

    /** Texto com espaços é tratado como descrição; códigos de barras não têm espaços. */
    private fun pareceDescricao(valor: String): Boolean = valor.trim().contains(' ')

    /**
     * Parser de linha CSV compatível com RFC4180: campos entre aspas podem
     * conter o delimitador e aspas literais escapadas como duas aspas ("").
     */
    private fun parseCsvLine(line: String, delimiter: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch.toString() == delimiter && !inQuotes -> {
                    tokens.add(sb.toString())
                    sb.setLength(0)
                }
                else -> sb.append(ch)
            }
            i++
        }
        tokens.add(sb.toString())
        return tokens
    }

    fun exportContagensToCsv(context: Context, contagens: List<Contagem>): Uri? {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

        // BOM para o Excel reconhecer o arquivo como UTF-8 e exibir os acentos corretamente
        val sb = StringBuilder("﻿")
        sb.append("codigo_barras;descricao_endereco;operador;data_hora_inicio;data_hora_fim;tempo_gasto_segundos;status;observacao;qtd_esperada;qtd_contada;endereco_cadastrado\n")

        for (c in contagens) {
            val inicioStr = dateFormat.format(Date(c.dataHoraInicio))
            val fimStr = dateFormat.format(Date(c.dataHoraFim))
            val obsStr = (c.observacao ?: "").replace(";", "-").replace("\n", " ")
            val esperada = c.qtdEsperada?.toString() ?: ""
            val contada = c.qtdContada?.toString() ?: ""

            sb.append("${c.codigoBarras};\"${c.descricaoEndereco}\";\"${c.operador}\";\"$inicioStr\";\"$fimStr\";${c.tempoGastoSegundos};\"${c.status}\";\"$obsStr\";$esperada;$contada;${if (c.enderecoCadastrado) "SIM" else "NAO"}\n")
        }

        val fileName = "Relatorio_Contagem_${fileDateFormat.format(Date())}.csv"
        val exportDir = File(context.cacheDir, "reports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val file = File(exportDir, fileName)
        FileOutputStream(file).use { out ->
            out.write(sb.toString().toByteArray(Charsets.UTF_8))
        }

        return try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.contagem.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareCsvFile(context: Context, fileUri: Uri) {
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Relatório de Contagem de Endereços - $dateStr")
            putExtra(Intent.EXTRA_TEXT, "Segue em anexo o relatório detalhado das contagens de endereços realizadas em $dateStr.")
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Compartilhar Relatório de Contagem")
        context.startActivity(chooser)
    }
}
