package com.example.fluej.ui.membros

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.formatarHoras
import com.example.fluej.data.model.DesempenhoMembro
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.MensagensCarregamento
import com.example.fluej.ui.components.TelaComCarregamento
import com.example.fluej.ui.viewmodels.DesempenhoViewModel

@Composable
fun TelaDesempenhoScreen(
    membroId: String,
    onBack: () -> Unit,
    onNavigateBottomBar: (String) -> Unit,
    viewModel: DesempenhoViewModel = viewModel(),
) {
    var meses by remember { mutableIntStateOf(6) }

    LaunchedEffect(membroId, meses) {
        viewModel.carregar(membroId, meses)
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                selectedTab = Screen.Members.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { padding ->
        TelaComCarregamento(
            carregando = viewModel.carregando,
            mensagens = MensagensCarregamento.perfilMembro,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
            ) {
                TextButton(onClick = onBack) {
                    Text("← Voltar para membros")
                }

                Text(
                    text = "Desempenho individual",
                    style = MaterialTheme.typography.headlineSmall,
                )

                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 6, 12, 24).forEach { periodo ->
                        FilterChip(
                            selected = meses == periodo,
                            onClick = { meses = periodo },
                            label = { Text("${periodo}m") },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                viewModel.erro?.let { mensagem ->
                    Text(mensagem, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.carregar(membroId, meses) }) {
                        Text("Tentar novamente")
                    }
                }

                viewModel.desempenho?.let { dados ->
                    ConteudoDesempenho(dados)
                }
            }
        }
    }
}

@Composable
private fun ConteudoDesempenho(dados: DesempenhoMembro) {
    val total = dados.totalPontos
    val ativos = dados.pontosAtivos
    val passivos = dados.pontosPassivos
    val maiorPontuacao =
        (
            dados.pontosPorMes.maxOfOrNull {
                PontosTempo.paraMinutos(it.pontos)
            } ?: 1L
        ).coerceAtLeast(1L)

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(dados.membro.nome, style = MaterialTheme.typography.titleLarge)
                    Text("${dados.membro.cargo} • ${dados.membro.setor}")
                    Text(
                        if (dados.membro.ativo) "Ativo" else "Inativo",
                        color =
                            if (dados.membro.ativo) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IndicadorDesempenho(
                        titulo = "Pontos ativos",
                        valor = PontosTempo.formatar(ativos),
                        modifier = Modifier.weight(1f),
                    )
                    IndicadorDesempenho(
                        titulo = "Pontos passivos",
                        valor = PontosTempo.formatar(passivos),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IndicadorDesempenho(
                        titulo = "Total H.MM",
                        valor = PontosTempo.formatar(total),
                        modifier = Modifier.weight(1f),
                    )
                    IndicadorDesempenho(
                        titulo = "Horas acumuladas",
                        valor = formatarHoras(dados.totalHoras),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Text("Histórico mensal", style = MaterialTheme.typography.titleMedium)
        }

        if (dados.pontosPorMes.isEmpty()) {
            item { Text("Nenhuma atividade encontrada no período.") }
        } else {
            items(dados.pontosPorMes) { item ->
                val minutos = PontosTempo.paraMinutos(item.pontos)
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(item.mes, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Ativos ${PontosTempo.formatar(item.pontosAtivos)} · " +
                                "Passivos ${PontosTempo.formatar(item.pontosPassivos)}",
                        )
                        Text(
                            "Total ${PontosTempo.formatar(item.pontos)} H.MM · ${formatarHoras(item.horas)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        LinearProgressIndicator(
                            progress = { (minutos.toFloat() / maiorPontuacao).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        item { Text("Projetos vinculados", style = MaterialTheme.typography.titleMedium) }

        if (dados.projetos.isEmpty()) {
            item { Text("Nenhum projeto vinculado.") }
        } else {
            items(dados.projetos) { projeto ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(projeto.nome, style = MaterialTheme.typography.titleSmall)
                        Text("${projeto.totalPontos ?: 0} pontos no projeto")
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicadorDesempenho(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.bodySmall)
            Text(valor, style = MaterialTheme.typography.titleLarge)
        }
    }
}
