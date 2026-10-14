package com.coletor.apps.contagem.domain.model

data class Contagem(
    val id: Long = 0,
    val codigoBarras: String,
    val descricaoEndereco: String,
    val operador: String,
    val dataHoraInicio: Long,
    val dataHoraFim: Long,
    val tempoGastoSegundos: Int,
    val status: String,
    val observacao: String? = null,
    val qtdEsperada: Int? = null,
    val qtdContada: Int? = null,
    val enderecoCadastrado: Boolean = true
)
