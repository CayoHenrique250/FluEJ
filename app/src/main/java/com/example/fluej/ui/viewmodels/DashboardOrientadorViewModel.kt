package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.ActivityRepository
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.MemberRepository
import com.example.fluej.data.Periodo
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.ProjectRepository
import com.example.fluej.data.ReportDates
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.repository.DashboardRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardOrientadorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val apiRepository = ApiRepository(database.apiCacheDao())
    private val dashboardRepository =
        DashboardRepository(
            desempenhoDao = database.desempenhoDao(),
            apiRepository = apiRepository,
        )
    private val memberRepository = MemberRepository(database.memberDao())
    private val activityRepository = ActivityRepository(database.activityDao())
    private val projectRepository = ProjectRepository(database)

    private val _uiState = MutableStateFlow(DashboardOrientadorUiState())
    val uiState = _uiState.asStateFlow()

    fun atualizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true) }
            try {
                val historico = dashboardRepository.desempenhoMensal()
                memberRepository.sincronizarPendentes()
                activityRepository.sincronizarPendentes()
                projectRepository.sincronizarPendentes()
                memberRepository.baixarDoSupabase()
                activityRepository.baixarDoSupabase()
                projectRepository.baixarDoSupabase()

                val membros = memberRepository.getMembrosLocais().filter { it.ativo }
                val (inicio, fim) = ReportDates.intervalo(Periodo.MENSAL)
                val totais = activityRepository.totaisPorMembro(inicio, fim)

                val rankingLocal =
                    membros.map { membro ->
                        val pontuacao = totais[membro.id]
                        RankingItem(
                            nome = membro.nome,
                            pontosAtivos = pontuacao?.pontosAtivos ?: 0f,
                            pontosPassivos = 0f,
                        )
                    }.sortedWith(
                        compareByDescending<RankingItem> { PontosTempo.paraMinutos(it.pontos) }
                            .thenBy { it.nome.lowercase() },
                    )

                val ranking =
                    try {
                        apiRepository.ranking("desc").dados.itens.map { item ->
                            RankingItem(
                                nome = item.nome,
                                pontosAtivos = item.pontosAtivos,
                                pontosPassivos = item.pontosPassivos,
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w("ApiErro", "Ranking da API indisponível; usando pontos ativos locais: ${e.message}")
                        rankingLocal
                    }

                val ativos = PontosTempo.somar(ranking.map { it.pontosAtivos })
                val passivos = PontosTempo.somar(ranking.map { it.pontosPassivos })
                val total = PontosTempo.somar(listOf(ativos, passivos))

                _uiState.update { estado ->
                    estado.copy(
                        desempenho = historico,
                        ranking = ranking,
                        totalMembros = ranking.size,
                        totalProjetos = projectRepository.getProjetosLocais().size,
                        totalPontosAtivos = ativos,
                        totalPontosPassivos = passivos,
                        totalPontos = total,
                        totalHoras = PontosTempo.horasDecimais(total),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ApiErro", "Dashboard orientador: ${e.message}", e)
            } finally {
                _uiState.update { it.copy(carregando = false) }
            }
        }
    }
}
