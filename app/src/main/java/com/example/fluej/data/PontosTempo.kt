package com.example.fluej.data

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

object PontosTempo {
    private val padraoEntrada = Regex("""^\d{0,6}([.,]\d{0,2})?$""")

    fun entradaPodeSerDigitada(valor: String): Boolean {
        if (valor.isEmpty()) return true
        if (!padraoEntrada.matches(valor)) return false

        val parteMinutos = valor.substringAfter('.', valor.substringAfter(',', ""))
        return parteMinutos.length < 2 || parteMinutos.toIntOrNull() in 0..59
    }

    fun normalizarEntrada(valor: String): String? {
        val texto = valor.trim().replace(',', '.')
        if (texto.isEmpty()) return null
        if (!texto.matches(Regex("""^\d{1,6}(\.\d{0,2})?$"""))) return null

        val horas = texto.substringBefore('.').toLongOrNull() ?: return null
        val minutosDigitados = if ('.' in texto) texto.substringAfter('.') else ""
        val minutosTexto = minutosDigitados.padEnd(2, '0')
        val minutos = minutosTexto.toIntOrNull() ?: return null

        if (minutos !in 0..59) return null
        return "$horas.${minutos.toString().padStart(2, '0')}"
    }

    fun parseEntrada(valor: String): Float? {
        val normalizado = normalizarEntrada(valor) ?: return null
        val horas = normalizado.substringBefore('.').toLongOrNull() ?: return null
        val minutos = normalizado.substringAfter('.').toIntOrNull() ?: return null
        return deMinutos(horas * 60L + minutos)
    }

    fun paraMinutos(valor: Float): Long {
        require(valor.isFinite() && valor >= 0f) {
            "A duração deve ser um número positivo."
        }

        val valorDecimal = BigDecimal(valor.toString())
        require(valorDecimal.scale() <= 2) {
            "A pontuação deve ter no máximo dois dígitos após o separador. Exemplo: 1.30."
        }
        val decimal = valorDecimal.setScale(2, RoundingMode.UNNECESSARY)
        val horas = decimal.toLong()
        val minutos =
            decimal
                .remainder(BigDecimal.ONE)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .toInt()

        require(minutos in 0..59) {
            "Os minutos devem estar entre 00 e 59. Exemplo válido: 1.30."
        }

        return horas * 60L + minutos
    }

    fun deMinutos(minutosTotais: Long): Float {
        require(minutosTotais >= 0) { "A duração não pode ser negativa." }

        val horas = minutosTotais / 60
        val minutos = minutosTotais % 60
        val texto = "$horas.${minutos.toString().padStart(2, '0')}"
        return BigDecimal(texto).toFloat()
    }

    fun somar(valores: Iterable<Float>): Float {
        val totalMinutos = valores.sumOf(::paraMinutos)
        return deMinutos(totalMinutos)
    }

    fun formatar(valor: Float): String {
        val totalMinutos = paraMinutos(valor)
        val horas = totalMinutos / 60
        val minutos = totalMinutos % 60
        return String.format(Locale.US, "%d.%02d", horas, minutos)
    }

    fun horasDecimais(valor: Float): Double = paraMinutos(valor) / 60.0

    fun formatarDuracao(valor: Float): String {
        val totalMinutos = paraMinutos(valor)
        val horas = totalMinutos / 60
        val minutos = totalMinutos % 60
        return when {
            horas > 0 && minutos > 0 -> "${horas}h ${minutos}min"
            horas > 0 -> "${horas}h"
            else -> "${minutos}min"
        }
    }
}
