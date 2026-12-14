package com.example.fluej.ui.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.Activity
import com.example.fluej.data.ActivityRepository
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.Member
import com.example.fluej.data.MemberRepository
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.Project
import com.example.fluej.data.ProjectRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate

class PontosViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val memberRepository = MemberRepository(db.memberDao())
    private val projectRepository = ProjectRepository(db)
    private val activityRepository = ActivityRepository(db.activityDao())

    var membros by mutableStateOf<List<Member>>(emptyList())
        private set
    var projetos by mutableStateOf<List<Project>>(emptyList())
        private set
    var membroSelecionado by mutableStateOf<Member?>(null)
        private set
    var projetoSelecionado by mutableStateOf<Project?>(null)
        private set

    var carregando by mutableStateOf(false)
        private set
    var carregandoProjetos by mutableStateOf(false)
        private set
    var salvando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var erro by mutableStateOf<String?>(null)
        private set

    fun carregarDados() {
        if (carregando) return

        viewModelScope.launch {
            carregando = true
            erro = null
            try {
                memberRepository.sincronizarPendentes()
                projectRepository.sincronizarPendentes()
                activityRepository.sincronizarPendentes()
                memberRepository.baixarDoSupabase()
                projectRepository.baixarDoSupabase()

                membros =
                    memberRepository.getMembrosLocais()
                        .filter { it.ativo }
                        .sortedBy { it.nome.lowercase() }
                projetos = projectRepository.getProjetosLocais()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível carregar os dados."
            } finally {
                carregando = false
            }
        }
    }

    fun selecionarMembro(member: Member) {
        membroSelecionado = member
        projetoSelecionado = null
        projetos = emptyList()
        mensagem = null
        erro = null

        viewModelScope.launch {
            carregandoProjetos = true
            try {
                projetos = projectRepository.getProjetosDoMembro(member.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = "Não foi possível carregar os projetos do membro."
            } finally {
                carregandoProjetos = false
            }
        }
    }

    fun selecionarProjeto(project: Project) {
        projetoSelecionado = project
        mensagem = null
        erro = null
    }

    fun salvarPontos(
        descricao: String,
        quantidade: Float,
        onConcluido: () -> Unit = {},
    ) {
        if (salvando) return

        val membro = membroSelecionado
        val projeto = projetoSelecionado

        if (membro == null) {
            erro = "Selecione um membro."
            return
        }
        if (projeto == null) {
            erro = "Selecione um projeto."
            return
        }
        if (descricao.isBlank()) {
            erro = "Informe a descrição do lançamento."
            return
        }

        val minutos =
            runCatching { PontosTempo.paraMinutos(quantidade) }.getOrElse {
                erro = it.message ?: "Informe uma duração válida em H.MM."
                return
            }
        if (minutos <= 0L) {
            erro = "Informe uma duração maior que zero."
            return
        }

        viewModelScope.launch {
            salvando = true
            erro = null
            mensagem = null
            try {
                val atividade =
                    Activity(
                        memberId = membro.id,
                        projectId = projeto.id,
                        data = LocalDate.now().toString(),
                        pontos = PontosTempo.deMinutos(minutos),
                        descricao = descricao.trim(),
                        tipoPontuacao = Activity.TIPO_ATIVO,
                    )

                val sincronizado = activityRepository.adicionarAtividade(atividade)
                mensagem =
                    if (sincronizado) {
                        "Pontuação ativa registrada e sincronizada."
                    } else {
                        "Pontuação salva no aparelho; a sincronização ficará pendente."
                    }
                onConcluido()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível registrar os pontos."
            } finally {
                salvando = false
            }
        }
    }

    fun limparMensagem() {
        mensagem = null
        erro = null
    }
}
