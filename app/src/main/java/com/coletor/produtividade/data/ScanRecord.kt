package com.coletor.produtividade.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records", indices = [Index(value = ["timestamp"])])
data class ScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cdb: String,        // código do endereço (bipado)
    val os: String = "",    // número da O.S. (bipado)
    val ean: String,        // código do produto (bipado)
    val quantidadeCaixas: Int = 1, // quantidade de caixas
    val timestamp: Long     // horário da bipagem em millis (System.currentTimeMillis())
)
