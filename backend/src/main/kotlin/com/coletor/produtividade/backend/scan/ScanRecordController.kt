package com.coletor.produtividade.backend.scan

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/scan-records")
class ScanRecordController(private val service: ScanRecordService) {

    @PostMapping
    fun receberLote(@Valid @RequestBody body: ScanRecordBatchRequest): ResponseEntity<ScanRecordBatchResult> {
        val resultado = service.salvarLote(body.registros)
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado)
    }
}
