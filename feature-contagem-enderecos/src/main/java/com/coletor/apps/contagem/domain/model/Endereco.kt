package com.coletor.apps.contagem.domain.model

data class Endereco(
    val codigoBarras: String,
    val descricaoEndereco: String,
    val dataImportacao: Long
)
