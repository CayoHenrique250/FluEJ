package com.example.fluej.ui.viewmodels

import com.example.fluej.data.model.DesempenhoMensal

data class DashboardOrientadorUiState(
    val ranking: List<RankingItem> = emptyList(),
    val desempenho: List<DesempenhoMensal> = emptyList(),
    val totalMembros: Int = 0,
    val totalProjetos: Int = 0,
    val totalPontos: Int = 0,
    val totalHoras: Double = 0.0,
    val carregando: Boolean = false
)