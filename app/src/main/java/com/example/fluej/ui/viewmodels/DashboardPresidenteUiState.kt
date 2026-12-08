package com.example.fluej.ui.viewmodels

import com.example.fluej.data.api.RankingItemDto
import com.example.fluej.data.model.DesempenhoMensal

data class DashboardPresidenteUiState(
    val desempenho: List<DesempenhoMensal> = emptyList(),
    val totalProjetos: Int = 0,
    val totalMembros: Int = 0,
    val totalPontos: Int = 0,
    val totalHoras: Double = 0.0,
    val ranking: List<RankingItemDto> = emptyList(),
    val carregando: Boolean = false,
    val usandoCache: Boolean = false,
    val erro: String? = null
)