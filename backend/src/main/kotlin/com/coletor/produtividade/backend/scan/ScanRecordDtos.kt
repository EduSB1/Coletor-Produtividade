package com.coletor.produtividade.backend.scan

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import java.time.LocalDateTime

data class ScanRecordRequest(
    val deviceId: String?,

    @field:NotBlank
    val cdb: String,

    val os: String?,

    @field:NotBlank
    val ean: String,

    @field:PositiveOrZero
    val quantidadeCaixas: Int,

    @field:NotNull
    val coletadoEm: LocalDateTime,
)

data class ScanRecordBatchRequest(
    @field:NotEmpty
    @field:Valid
    val registros: List<ScanRecordRequest>,
)

data class ScanRecordResponse(
    val id: Long,
    val deviceId: String?,
    val cdb: String,
    val os: String?,
    val ean: String,
    val quantidadeCaixas: Int,
    val coletadoEm: LocalDateTime,
) {
    companion object {
        fun from(entity: ScanRecordEntity) = ScanRecordResponse(
            id = requireNotNull(entity.id),
            deviceId = entity.deviceId,
            cdb = entity.cdb,
            os = entity.os,
            ean = entity.ean,
            quantidadeCaixas = entity.quantidadeCaixas,
            coletadoEm = entity.coletadoEm,
        )
    }
}
