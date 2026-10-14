package com.coletor.apps.coletor

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.coletor.apps.coletor.data.ScanRecord
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CsvExporter {

    suspend fun exportar(context: Context, registros: List<ScanRecord>): Uri = withContext(Dispatchers.IO) {
        val pastaRelatorios = File(context.cacheDir, "relatorios")
        check(pastaRelatorios.exists() || pastaRelatorios.mkdirs()) {
            "Não foi possível criar a pasta de relatórios"
        }
        pastaRelatorios.listFiles()?.forEach { it.delete() }

        val formatoArquivo = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale("pt", "BR"))
        val nomeArquivo = "relatorio_${formatoArquivo.format(Date())}.csv"
        val arquivo = File(pastaRelatorios, nomeArquivo)

        val formatoHora = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("pt", "BR"))

        FileWriter(arquivo).use { writer ->
            writer.append("CDB (Endereço);O.S.;EAN (Produto);Qtd. Caixas;Data/Hora\n")
            for (registro in registros) {
                writer.append(
                    listOf(
                        registro.cdb,
                        registro.os,
                        registro.ean,
                        registro.quantidadeCaixas.toString(),
                        formatoHora.format(Date(registro.timestamp))
                    ).joinToString(";") { protegerCampo(it) }
                )
                writer.append('\n')
            }
        }

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.coletor.fileprovider",
            arquivo
        )
    }

    /** Escapa CSV e impede que planilhas interpretem uma bipagem como fórmula. */
    internal fun protegerCampo(valor: String): String {
        val normalizado = if (valor.firstOrNull() in setOf('=', '+', '-', '@')) "'$valor" else valor
        return "\"${normalizado.replace("\"", "\"\"")}\""
    }
}
