package com.coletor.produtividade

import android.content.Context

/**
 * Identifica a coletora pelo tamanho físico real da tela (pixels), não por
 * dp/densidade — assim a detecção nunca depende de como o Android classifica
 * a densidade do aparelho e nunca "vaza" para um celular ou tablet comum, que
 * teria uma resolução física diferente mesmo que caia na mesma faixa de dp.
 */
fun isColetora(context: Context): Boolean {
    val metrics = context.resources.displayMetrics
    val menor = minOf(metrics.widthPixels, metrics.heightPixels)
    val maior = maxOf(metrics.widthPixels, metrics.heightPixels)
    return menor == 480 && maior == 800
}
