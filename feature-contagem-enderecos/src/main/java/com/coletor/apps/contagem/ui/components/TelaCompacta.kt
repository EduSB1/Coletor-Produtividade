package com.coletor.apps.contagem.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Detecta telas físicas pequenas (ex.: coletoras de depósito, ~480x800px),
 * mesmo critério conceitual usado em isColetora() no módulo Coletor de
 * Produtividade — aqui em dp, já que o Compose não trabalha em pixels.
 */
@Composable
@ReadOnlyComposable
fun isTelaCompacta(): Boolean {
    val config = LocalConfiguration.current
    val menorLado = minOf(config.screenWidthDp, config.screenHeightDp)
    return menorLado <= 600
}
