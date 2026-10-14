package com.coletor.apps.contagem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contagens")
data class ContagemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val codigo_barras: String,
    val descricao_endereco: String,
    val operador: String,
    val data_hora_inicio: Long,
    val data_hora_fim: Long,
    val tempo_gasto_segundos: Int,
    val status: String, // "OK" ou "DIVERGENCIA"
    val observacao: String? = null,
    val qtd_esperada: Int? = null,
    val qtd_contada: Int? = null,
    val endereco_cadastrado: Boolean = true
)
