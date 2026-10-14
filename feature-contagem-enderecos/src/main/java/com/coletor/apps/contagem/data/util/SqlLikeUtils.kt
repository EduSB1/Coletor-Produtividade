package com.coletor.apps.contagem.data.util

/**
 * Escapa os curingas do SQL LIKE (%, _) e o próprio caractere de escape (\)
 * num valor digitado pelo usuário, para uso com `LIKE ... ESCAPE '\'`.
 */
fun escapeSqlLike(value: String): String {
    return value
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
}
