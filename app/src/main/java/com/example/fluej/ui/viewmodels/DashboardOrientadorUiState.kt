package com.example.fluej.ui.viewmodels

import com.example.fluej.data.DesempenhoMensal

data class DashboardOrientadorUiState(
    val ranking: List<RankingItem> = emptyList(),
    val desempenho: List<DesempenhoMensal> = emptyList(),
    val totalMembros: Int = 0,
    val totalProjetos: Int = 0,
    val totalPontosAtivos: Float = 0f,
    val totalPontosPassivos: Float = 0f,
    val totalPontos: Float = 0f,
    val totalHoras: Double = 0.0,
    val carregando: Boolean = false,
)
