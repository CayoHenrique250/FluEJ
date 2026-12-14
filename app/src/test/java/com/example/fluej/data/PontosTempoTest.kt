package com.example.fluej.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PontosTempoTest {
    @Test
    fun `converte H MM para minutos`() {
        assertEquals(90L, PontosTempo.paraMinutos(1.30f))
        assertEquals(165L, PontosTempo.paraMinutos(2.45f))
        assertEquals(15L, PontosTempo.paraMinutos(0.15f))
    }

    @Test
    fun `soma com transporte de minutos para hora`() {
        assertEquals("3.10", PontosTempo.formatar(PontosTempo.somar(listOf(1.30f, 1.40f))))
        assertEquals("1.15", PontosTempo.formatar(PontosTempo.somar(listOf(0.45f, 0.30f))))
    }

    @Test
    fun `normaliza e valida entrada`() {
        assertEquals("1.30", PontosTempo.normalizarEntrada("1.3"))
        assertEquals("2.00", PontosTempo.normalizarEntrada("2"))
        assertNull(PontosTempo.normalizarEntrada("1.60"))
        assertNull(PontosTempo.normalizarEntrada("1.75"))
        assertTrue(PontosTempo.entradaPodeSerDigitada("1.5"))
        assertFalse(PontosTempo.entradaPodeSerDigitada("1.60"))
    }
}
