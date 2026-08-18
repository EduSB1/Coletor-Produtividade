package com.coletor.produtividade

/**
 * Limites baseados em dados reais do WinThor (Oracle), consultados em 2026-08-17:
 * - CDB: PCENDERECO.CODENDERECO tem 5 dígitos em 4122 dos 4128 endereços cadastrados.
 * - EAN: PCPRODUT.CODAUXILIAR tem 13 dígitos (EAN-13) em 3070 dos ~3108 produtos;
 *   o restante varia entre 8 (EAN-8), 12 (UPC-A) e 14 (GTIN-14) dígitos — a faixa
 *   completa do padrão GS1 de código de barras.
 * O.S. não tem coluna correspondente usada no WinThor (NUMOS existe no schema mas
 * está sempre nulo); é um número de romaneio impresso no depósito, sem padrão
 * confirmado — o limite abaixo é uma margem de segurança, não um valor validado.
 */
object ValidacaoCampos {
    const val CDB_MIN = 1
    const val CDB_MAX = 6

    const val OS_MIN = 1
    const val OS_MAX = 10

    const val EAN_MIN = 8
    const val EAN_MAX = 14

    const val QTD_CAIXAS_MAX = 999

    private fun apenasDigitos(texto: String) = texto.isNotEmpty() && texto.all { it.isDigit() }

    fun cdbValido(texto: String) = apenasDigitos(texto) && texto.length in CDB_MIN..CDB_MAX
    fun osValido(texto: String) = apenasDigitos(texto) && texto.length in OS_MIN..OS_MAX
    fun eanValido(texto: String) = apenasDigitos(texto) && texto.length in EAN_MIN..EAN_MAX
}
