package com.example.fluej.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.DesempenhoMensal
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.api.RankingItemDto
import com.example.fluej.data.formatarHoras
import com.example.fluej.data.sampleDataDesempenho
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.MensagensCarregamento
import com.example.fluej.ui.components.RankingHorasItem
import com.example.fluej.ui.components.SinoNotificacoes
import com.example.fluej.ui.components.TelaComCarregamento
import com.example.fluej.ui.theme.*
import com.example.fluej.ui.viewmodels.DashboardPresidenteViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardPresidenteScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateBottomBar: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardPresidenteViewModel = viewModel(),
) {
    LaunchedEffect(Unit) { viewModel.atualizar() }

    val uiState by viewModel.uiState.collectAsState()

    DashboardPresidenteConteudo(
        totalMembros = uiState.totalMembros,
        totalProjetos = uiState.totalProjetos,
        totalPontosAtivos = uiState.totalPontosAtivos,
        totalPontosPassivos = uiState.totalPontosPassivos,
        totalPontos = uiState.totalPontos,
        totalHoras = uiState.totalHoras,
        desempenho = uiState.desempenho,
        ranking = uiState.ranking,
        carregando = uiState.carregando,
        usandoCache = uiState.usandoCache,
        erro = uiState.erro,
        onNavigateToRegister = onNavigateToRegister,
        onNavigateBottomBar = onNavigateBottomBar,
        onLogout = onLogout,
    )
}

private const val RANKING_RESUMIDO = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardPresidenteConteudo(
    totalMembros: Int,
    totalProjetos: Int,
    totalPontosAtivos: Float,
    totalPontosPassivos: Float,
    totalPontos: Float,
    totalHoras: Double,
    desempenho: List<DesempenhoMensal>,
    ranking: List<RankingItemDto>,
    carregando: Boolean,
    usandoCache: Boolean,
    erro: String?,
    onNavigateToRegister: () -> Unit,
    onNavigateBottomBar: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val formatoInteiro = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"))
    var desempenhoExpandido by remember { mutableStateOf(false) }
    var rankingExpandido by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight),
                title = {
                    Text("FluEJ", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = TextPrimary)
                },
                actions = {
                    SinoNotificacoes()
                    TextButton(onClick = onLogout) {
                        Text("Sair", color = TextPrimary)
                    }
                },
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = Screen.Home.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { paddingValues ->
        TelaComCarregamento(
            carregando = carregando,
            mensagens = MensagensCarregamento.dashboardGeral,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column {
                    Text(
                        text = "Olá, Presidente!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Aqui está um resumo da sua EJ.",
                        fontSize = 16.sp,
                        color = TextPrimary,
                    )
                }

                if (usandoCache) {
                    Text(
                        text = "Mostrando dados salvos no aparelho.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                    )
                }

                if (erro != null && ranking.isEmpty()) {
                    Text(
                        text = erro,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CartaoMetrica(
                        valor = formatoInteiro.format(totalMembros),
                        rotulo = "Membros ativos",
                        modifier = Modifier.weight(1f),
                    )
                    CartaoMetrica(
                        valor = totalProjetos.toString(),
                        rotulo = "Projetos ativos",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CartaoMetrica(
                        valor = PontosTempo.formatar(totalPontosAtivos),
                        rotulo = "Pontos ativos (H.MM)",
                        modifier = Modifier.weight(1f),
                    )
                    CartaoMetrica(
                        valor = PontosTempo.formatar(totalPontosPassivos),
                        rotulo = "Pontos passivos (H.MM)",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CartaoMetrica(
                        valor = PontosTempo.formatar(totalPontos),
                        rotulo = "Total (H.MM)",
                        modifier = Modifier.weight(1f),
                    )
                    CartaoMetrica(
                        valor = formatarHoras(totalHoras),
                        rotulo = "Horas acumuladas",
                        modifier = Modifier.weight(1f),
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, GrayBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Desempenho geral", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                            Text(
                                text = if (desempenhoExpandido) "Ver menos" else "Ver mais",
                                fontSize = 12.sp,
                                color = TextPrimary,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable { desempenhoExpandido = !desempenhoExpandido },
                            )
                        }
                        Text("Pontos por mês", fontSize = 11.sp, color = TextSecondary)
                        GraficoBarras(valores = if (desempenhoExpandido) desempenho else desempenho.take(6))
                    }
                }

                Text(
                    text = "Ranking de horas acumuladas",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary,
                )
                if (ranking.isEmpty()) {
                    if (!carregando && erro == null) {
                        Text(
                            text = "Nenhum membro no ranking ainda.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    }
                } else {
                    val rankingVisivel = if (rankingExpandido) ranking else ranking.take(RANKING_RESUMIDO)
                    val maximoMinutos =
                        ranking.maxOfOrNull { PontosTempo.paraMinutos(it.pontos.coerceAtLeast(0f)) } ?: 0L

                    rankingVisivel.forEach { item ->
                        RankingHorasItem(
                            nome = item.nome,
                            pontosHMM = item.pontos,
                            maximoMinutos = maximoMinutos,
                        )
                    }
                    if (ranking.size > RANKING_RESUMIDO) {
                        Text(
                            text = if (rankingExpandido) "Ver menos" else "Ver mais",
                            fontSize = 12.sp,
                            color = TextPrimary,
                            textDecoration = TextDecoration.Underline,
                            modifier =
                                Modifier
                                    .align(Alignment.End)
                                    .clickable { rankingExpandido = !rankingExpandido },
                        )
                    }
                }
                Text(
                    text = "Ações rápidas",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AcaoRapida(
                        texto = "Cadastrar membros",
                        icone = Icons.Default.PersonAdd,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToRegister,
                    )
                    AcaoRapida(
                        texto = "Registrar pontos",
                        icone = Icons.Default.Star,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateBottomBar(Screen.Pontos.route) },
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AcaoRapida(
    texto: String,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GrayBorder),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Icon(icone, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(texto, fontSize = 12.sp, color = TextPrimary, maxLines = 1)
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardPresidentePreview() {
    FluEJTheme {
        DashboardPresidenteConteudo(
            totalMembros = 28,
            totalProjetos = 5,
            totalPontosAtivos = 18.30f,
            totalPontosPassivos = 5.15f,
            totalPontos = 23.45f,
            totalHoras = 245.0,
            desempenho = sampleDataDesempenho,
            ranking =
                listOf(
                    RankingItemDto("1", "Ana Clara", "Diretora", "Projetos", 2.30f, 1.45f, 0.45f, 2.5),
                    RankingItemDto("2", "Bruno Lima", "Analista", "Comercial", 1.50f, 1.30f, 0.20f, 1.83),
                    RankingItemDto("3", "Carla Souza", "Analista", "Financeiro", 1.00f, 0.50f, 0.50f, 1.0),
                    RankingItemDto("4", "Diego Alves", "Trainee", "Projetos", 0.20f, 0.20f, 0f, 0.33),
                    RankingItemDto("5", "Eduarda Reis", "Trainee", "Comercial", 0.10f, 0.10f, 0f, 0.17),
                ),
            carregando = false,
            usandoCache = false,
            erro = null,
            onNavigateToRegister = {},
            onNavigateBottomBar = {},
            onLogout = {},
        )
    }
}
