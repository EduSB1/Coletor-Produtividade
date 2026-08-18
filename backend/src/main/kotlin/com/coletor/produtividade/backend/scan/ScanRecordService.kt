package com.coletor.produtividade.backend.scan

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class ScanRecordBatchResult(
    val salvos: List<ScanRecordResponse>,
    val duplicados: Int,
)

@Service
class ScanRecordService(private val repository: ScanRecordRepository) {

    @Transactional
    fun salvarLote(requests: List<ScanRecordRequest>): ScanRecordBatchResult {
        var duplicados = 0
        val salvos = requests.mapNotNull { request ->
            val jaExiste = repository.existsByDeviceIdAndCdbAndOsAndEanAndColetadoEm(
                request.deviceId, request.cdb, request.os, request.ean, request.coletadoEm,
            )
            if (jaExiste) {
                duplicados++
                null
            } else {
                val entity = ScanRecordEntity(
                    deviceId = request.deviceId,
                    cdb = request.cdb,
                    os = request.os,
                    ean = request.ean,
                    quantidadeCaixas = request.quantidadeCaixas,
                    coletadoEm = request.coletadoEm,
                )
                ScanRecordResponse.from(repository.save(entity))
            }
        }
        return ScanRecordBatchResult(salvos, duplicados)
    }
}
