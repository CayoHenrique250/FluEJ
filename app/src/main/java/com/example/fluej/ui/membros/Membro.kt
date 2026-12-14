package com.example.fluej.ui.membros

data class Membro(
    val nome: String,
    val cargo: String,
    val pontos: Float,
    val ativo: Boolean,
    val id: String = "",
    val setor: String = "",
    val pontosAtivos: Float = 0f,
    val pontosPassivos: Float = 0f,
)
