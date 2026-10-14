package com.coletor.apps.contagem.ui.components

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Encerra a Activity do módulo, retornando ao menu inicial do app-casca
 * (que fica na posição anterior da pilha de Activities, já que este módulo
 * é aberto por Intent a partir de lá).
 */
@Composable
fun BotaoVoltarAoMenu() {
    val activity = LocalContext.current as? Activity
    IconButton(onClick = { activity?.finish() }) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar ao menu")
    }
}
