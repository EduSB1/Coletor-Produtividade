package com.coletor.produtividade.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class ScanRecordEnvio(
    val deviceId: String?,
    val cdb: String,
    val os: String?,
    val ean: String,
    val quantidadeCaixas: Int,
    val coletadoEm: String,
)

data class ScanRecordLoteEnvio(val registros: List<ScanRecordEnvio>)

data class ScanRecordLoteResposta(
    val salvos: List<Any> = emptyList(),
    val duplicados: Int = 0,
)

interface ScanRecordApi {
    @POST("api/scan-records")
    suspend fun enviarLote(@Body lote: ScanRecordLoteEnvio): Response<ScanRecordLoteResposta>
}
