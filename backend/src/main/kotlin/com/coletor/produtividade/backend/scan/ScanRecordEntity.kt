package com.coletor.produtividade.backend.scan

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.time.OffsetDateTime

@Entity
@Table(name = "scan_records")
class ScanRecordEntity(
    @Column(name = "device_id")
    var deviceId: String?,

    @Column(nullable = false)
    var cdb: String,

    @Column(name = "os")
    var os: String?,

    @Column(nullable = false)
    var ean: String,

    @Column(name = "quantidade_caixas", nullable = false)
    var quantidadeCaixas: Int,

    @Column(name = "coletado_em", nullable = false)
    var coletadoEm: LocalDateTime,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @Column(name = "recebido_em", insertable = false, updatable = false)
    var recebidoEm: OffsetDateTime? = null
        protected set

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ScanRecordEntity) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String =
        "ScanRecordEntity(id=$id, deviceId=$deviceId, cdb=$cdb, os=$os, ean=$ean, quantidadeCaixas=$quantidadeCaixas, coletadoEm=$coletadoEm)"
}
