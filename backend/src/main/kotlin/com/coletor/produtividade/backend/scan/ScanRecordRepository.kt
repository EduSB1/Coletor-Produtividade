package com.coletor.produtividade.backend.scan

import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface ScanRecordRepository : JpaRepository<ScanRecordEntity, Long> {
    fun existsByDeviceIdAndCdbAndOsAndEanAndColetadoEm(
        deviceId: String?,
        cdb: String,
        os: String?,
        ean: String,
        coletadoEm: LocalDateTime,
    ): Boolean
}
