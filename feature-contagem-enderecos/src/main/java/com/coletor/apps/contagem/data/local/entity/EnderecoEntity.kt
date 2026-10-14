package com.coletor.apps.contagem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enderecos")
data class EnderecoEntity(
    @PrimaryKey
    val codigo_barras: String,
    val descricao_endereco: String,
    val data_importacao: Long = System.currentTimeMillis()
)
