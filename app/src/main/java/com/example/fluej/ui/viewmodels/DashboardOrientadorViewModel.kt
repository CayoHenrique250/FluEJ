package com.example.fluej.ui.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.model.DesempenhoMensal
import com.example.fluej.data.sampleDataDesempenho
import kotlinx.coroutines.launch
import android.util.Log
import com.example.fluej.data.repository.ActivityRepository
import com.example.fluej.data.repository.MemberRepository
import com.example.fluej.data.Periodo
import com.example.fluej.data.ReportDates
import kotlinx.coroutines.CancellationException
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
class DashboardOrientadorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DashboardRepository(
        desempenhoDao = AppDatabase.getDatabase(application).desempenhoDao(),
        apiRepository = ApiRepository(AppDatabase.getDatabase(application).apiCacheDao())
    )
    private val memberRepository = MemberRepository(AppDatabase.getDatabase(application).memberDao())
    private val activityRepository = ActivityRepository(AppDatabase.getDatabase(application).activityDao())

    private val _uiState = MutableStateFlow(DashboardOrientadorUiState())
    val uiState = _uiState.asStateFlow()
    fun atualizar() {
        viewModelScope.launch {
            _uiState.update { estado -> estado.copy(carregando = true) }
            try {
                val registros = repository.desempenhoMensal()
                _uiState.update { estado ->
                    estado.copy(
                        desempenho = registros,
                        totalPontos = registros.sumOf { it.pontos },
                        totalHoras = registros.sumOf { it.horas },
                        totalMembros = registros.lastOrNull()?.membrosAtivos ?: 0,
                        totalProjetos = registros.lastOrNull()?.projetosAtivos ?: 0
                    )
                }
                carregarRanking()
                try {
                    memberRepository.baixarDoSupabase()
                    activityRepository.baixarDoSupabase()
                    carregarRanking()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("ApiErro", "Ranking: ${e.message}", e)
                }
            } finally {
                _uiState.update { estado -> estado.copy(carregando = false) }
            }
        }
    }
    private suspend fun carregarRanking() {
        val (inicio, fim) = ReportDates.intervalo(Periodo.MENSAL)

        val membros = memberRepository.getMembrosLocais().filter { it.ativo }

        val pontosPorMembro = activityRepository.getPorPeriodo(inicio, fim)
            .groupBy { it.memberId }
            .mapValues { (_, lista) -> lista.sumOf { it.pontos } }

        val rankingCalculado = membros
            .map { RankingItem(it.nome, pontosPorMembro[it.id] ?: 0) }
            .sortedWith(compareByDescending<RankingItem> { it.pontos }.thenBy { it.nome.lowercase() })
        _uiState.update { estado -> estado.copy(ranking = rankingCalculado) }
    }
}