package com.example.fluej.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

object MensagensCarregamento {
    val dashboardRH =
        listOf(
            "Carregando informações do setor…",
            "Atualizando membros e projetos…",
            "Calculando o ranking de pontuação…",
            "Buscando documentos pendentes…",
        )

    val dashboardGeral =
        listOf(
            "Carregando os indicadores…",
            "Atualizando o desempenho da empresa júnior…",
            "Reunindo pontuações e projetos…",
            "Organizando as informações…",
        )

    val cadastroMembro =
        listOf(
            "Salvando os dados do membro…",
            "Registrando o vínculo com a empresa júnior…",
            "Salvando os dados pessoais…",
            "Finalizando o cadastro…",
        )

    val cadastroProjeto =
        listOf(
            "Preparando o cadastro do projeto…",
            "Registrando as informações do projeto…",
            "Vinculando os membros selecionados…",
            "Finalizando o cadastro…",
        )

    val carregamentoMembros =
        listOf(
            "Buscando os membros do setor…",
            "Sincronizando os dados…",
            "Organizando a lista de membros…",
        )

    val perfilMembro =
        listOf(
            "Carregando o perfil do membro…",
            "Buscando os dados pessoais…",
            "Reunindo pontuação e projetos…",
            "Consultando os documentos…",
        )

    val carregandoPontosPassivos =
        listOf(
            "Carregando as configurações dos cargos…",
            "Consultando as pontuações semanais…",
            "Organizando os valores…",
        )

    val salvandoPontosPassivos =
        listOf(
            "Salvando as durações dos cargos…",
            "Atualizando as configurações…",
            "Finalizando…",
        )

    val creditandoPontosPassivos =
        listOf(
            "Calculando a pontuação por cargo…",
            "Verificando os membros ativos…",
            "Registrando os créditos semanais…",
        )

    val carregandoProjetosDoMembro =
        listOf(
            "Buscando os projetos do membro…",
            "Verificando os vínculos…",
            "Organizando as opções disponíveis…",
        )

    val registrandoPontos =
        listOf(
            "Validando a duração informada…",
            "Registrando a atividade…",
            "Sincronizando a pontuação…",
        )

    val carregandoRelatorios =
        listOf(
            "Carregando membros e atividades…",
            "Calculando pontos ativos e passivos…",
            "Organizando o relatório…",
        )

    val exportandoRelatorio =
        listOf(
            "Preparando a planilha…",
            "Organizando as colunas…",
            "Salvando o arquivo…",
        )

    val documentos =
        listOf(
            "Preparando o documento…",
            "Processando o arquivo…",
            "Aguardando a resposta do servidor…",
            "Quase lá…",
        )
}

@Composable
fun TelaComCarregamento(
    carregando: Boolean,
    mensagens: List<String>,
    modifier: Modifier = Modifier,
    mensagemLonga: String = "O servidor pode estar iniciando. A primeira requisição pode demorar um pouco…",
    conteudo: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier) {
        conteudo()

        if (carregando) {
            TelaCarregando(
                mensagens = mensagens,
                mensagemLonga = mensagemLonga,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun TelaCarregando(
    mensagens: List<String>,
    mensagemLonga: String = "O servidor pode estar iniciando. A primeira requisição pode demorar um pouco…",
    modifier: Modifier = Modifier,
) {
    val mensagensSeguras =
        remember(mensagens) {
            mensagens.ifEmpty { listOf("Carregando informações…") }
        }
    var indice by remember(mensagensSeguras) { mutableIntStateOf(0) }
    var segundos by remember(mensagensSeguras) { mutableIntStateOf(0) }

    LaunchedEffect(mensagensSeguras) {
        indice = 0
        segundos = 0
        while (true) {
            delay(2_000)
            segundos += 2
            indice = (indice + 1) % mensagensSeguras.size
        }
    }

    Box(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val evento = awaitPointerEvent()
                            evento.changes.forEach { it.consume() }
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(56.dp),
                strokeWidth = 5.dp,
            )
            Spacer(Modifier.height(24.dp))
            Crossfade(
                targetState = mensagensSeguras[indice],
                label = "mensagem-carregamento",
            ) { texto ->
                Text(
                    text = texto,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Aguarde um instante",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (segundos >= 10) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = mensagemLonga,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
