package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.ActivityRepository
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.MemberRepository
import com.example.fluej.data.Periodo
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.ProjectRepository
import com.example.fluej.data.ReportDates
import com.example.fluej.data.Session
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.api.DocumentoPendenteDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class RankingItem(
    val nome: String,
    val pontosAtivos: Float,
    val pontosPassivos: Float,
) {
    val pontos: Float
        get() = PontosTempo.somar(listOf(pontosAtivos, pontosPassivos))
}

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val memberRepository = MemberRepository(db.memberDao())
    private val activityRepository = ActivityRepository(db.activityDao())
    private val projectRepository = ProjectRepository(db)
    private val apiRepository = ApiRepository(db.apiCacheDao())

    var documentos by mutableStateOf<List<DocumentoPendenteDto>>(emptyList())
        private set

    var totalProjetos by mutableStateOf(0)
        private set

    val setor: String = Session.departmentOfManager

    var totalMembros by mutableStateOf(0)
        private set
    var totalPontosAtivos by mutableStateOf(0f)
        private set
    var totalPontosPassivos by mutableStateOf(0f)
        private set
    var totalPontos by mutableStateOf(0f)
        private set
    var totalHoras by mutableStateOf(0.0)
        private set

    var ranking by mutableStateOf<List<RankingItem>>(emptyList())
        private set
    var carregando by mutableStateOf(false)
        private set

    fun atualizar() {
        if (carregando) return
        viewModelScope.launch {
            carregando = true
            try {
                carregar()
                memberRepository.sincronizarPendentes()
                activityRepository.sincronizarPendentes()
                memberRepository.baixarDoSupabase()
                activityRepository.baixarDoSupabase()
                projectRepository.baixarDoSupabase()
                projectRepository.sincronizarPendentes()
                carregar()
                carregarDocumentos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ApiErro", "Dashboard RH: ${e.message}", e)
            } finally {
                carregando = false
            }
        }
    }

    private suspend fun carregarDocumentos() {
        try {
            documentos = apiRepository.documentosPendentes().dados
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ApiErro", "Documentos pendentes: ${e.message}", e)
        }
    }

    private suspend fun carregar() {
        val (inicio, fim) = ReportDates.intervalo(Periodo.MENSAL)
        val membros =
            memberRepository.getMembrosLocais()
                .filter { it.setor == setor && it.ativo }
        val totais = activityRepository.totaisPorMembro(inicio, fim)

        val rankingLocal =
            membros
                .map { membro ->
                    val pontos = totais[membro.id]

                    RankingItem(
                        nome = membro.nome,
                        pontosAtivos = pontos?.pontosAtivos ?: 0f,
                        pontosPassivos = 0f,
                    )
                }
                .sortedWith(
                    compareByDescending<RankingItem> { PontosTempo.paraMinutos(it.pontos) }
                        .thenBy { it.nome.lowercase() },
                )

        ranking =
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

        totalMembros = ranking.size
        totalPontosAtivos = PontosTempo.somar(ranking.map { it.pontosAtivos })
        totalPontosPassivos = PontosTempo.somar(ranking.map { it.pontosPassivos })
        totalPontos = PontosTempo.somar(listOf(totalPontosAtivos, totalPontosPassivos))
        totalHoras = PontosTempo.horasDecimais(totalPontos)
        totalProjetos = projectRepository.contarPorSetor(setor)
    }
}
