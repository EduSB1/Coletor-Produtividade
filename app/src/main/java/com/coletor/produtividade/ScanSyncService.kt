package com.coletor.produtividade

import android.content.Context
import com.coletor.produtividade.data.ScanRecord
import com.coletor.produtividade.network.ApiClient
import com.coletor.produtividade.network.ScanRecordEnvio
import com.coletor.produtividade.network.ScanRecordLoteEnvio
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ScanSyncService {

    sealed class Resultado {
        data class Sucesso(val salvos: Int, val duplicados: Int) : Resultado()
        data class Erro(val mensagem: String) : Resultado()
    }

    suspend fun enviar(context: Context, registros: List<ScanRecord>): Resultado = withContext(Dispatchers.IO) {
        val formatoIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val idDispositivo = deviceId(context)

        val lote = ScanRecordLoteEnvio(
            registros = registros.map { registro ->
                ScanRecordEnvio(
                    deviceId = idDispositivo,
                    cdb = registro.cdb,
                    os = registro.os,
                    ean = registro.ean,
                    quantidadeCaixas = registro.quantidadeCaixas,
                    coletadoEm = formatoIso.format(Date(registro.timestamp)),
                )
            }
        )

        try {
            val resposta = ApiClient.scanRecordApi.enviarLote(lote)
            if (resposta.isSuccessful) {
                val corpo = resposta.body()
                Resultado.Sucesso(corpo?.salvos?.size ?: 0, corpo?.duplicados ?: 0)
            } else {
                Resultado.Erro("Servidor respondeu ${resposta.code()}")
            }
        } catch (e: Exception) {
            android.util.Log.e("ScanSyncService", "Falha ao enviar lote", e)
            Resultado.Erro(e.toString())
        }
    }
}
