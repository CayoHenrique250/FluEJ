package com.example.fluej.ui.viewmodels

import com.example.fluej.data.DesempenhoMensal
import com.example.fluej.data.api.RankingItemDto

data class DashboardPresidenteUiState(
    val desempenho: List<DesempenhoMensal> = emptyList(),
    val totalProjetos: Int = 0,
    val totalMembros: Int = 0,
    val totalPontosAtivos: Float = 0f,
    val totalPontosPassivos: Float = 0f,
    val totalPontos: Float = 0f,
    val totalHoras: Double = 0.0,
    val ranking: List<RankingItemDto> = emptyList(),
    val carregando: Boolean = false,
    val usandoCache: Boolean = false,
    val erro: String? = null,
)
