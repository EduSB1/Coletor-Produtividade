package com.coletor.apps.contagem.domain.model

data class EstatisticaResumo(
    val totalCadastrado: Int = 0,
    val totalContados: Int = 0,
    val totalOk: Int = 0,
    val totalDivergencias: Int = 0,
    val tempoMedioSegundos: Double = 0.0,
    val naoContadosRestantes: Int = 0
)
