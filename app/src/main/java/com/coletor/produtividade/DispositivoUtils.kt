package com.coletor.produtividade

import android.content.Context
import android.provider.Settings

/**
 * Identifica telas físicas compactas comuns em coletoras. A altura reportada
 * pelo Android pode excluir as barras do sistema (por exemplo, 480x752 em um
 * painel 480x800), por isso a detecção usa uma faixa em vez de igualdade exata.
 */
fun isColetora(context: Context): Boolean {
    val metrics = context.resources.displayMetrics
    val menor = minOf(metrics.widthPixels, metrics.heightPixels)
    val maior = maxOf(metrics.widthPixels, metrics.heightPixels)
    return menor <= 600 && maior <= 1000
}

/** Identificador estável do aparelho, usado para rastrear a origem dos envios ao backend. */
fun deviceId(context: Context): String =
    Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "desconhecido"
