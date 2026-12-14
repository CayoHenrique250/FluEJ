package com.example.fluej.ui.membros

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.Options
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.MensagensCarregamento
import com.example.fluej.ui.components.TelaComCarregamento
import com.example.fluej.ui.viewmodels.MembrosViewModel

@Composable
fun TelaMembrosScreen(
    onMembroClick: (Membro) -> Unit = {},
    onNavigateBottomBar: (String) -> Unit,
    viewModel: MembrosViewModel = viewModel(),
) {
    var busca by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.atualizar()
                }
            }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val filtros =
        buildList {
            add("Todos")
            add("Ativos")
            add("Inativos")

            if (!viewModel.escopoPorSetor) {
                addAll(Options.setores)
            }
        }

    val membrosFiltrados =
        viewModel.membros.filter { membro ->
            val correspondeBusca =
                membro.nome.contains(busca, ignoreCase = true) ||
                    membro.cargo.contains(busca, ignoreCase = true)

            val correspondeFiltro =
                when (filtro) {
                    "Todos" -> true
                    "Ativos" -> membro.ativo
                    "Inativos" -> !membro.ativo
                    else -> membro.setor == filtro
                }

            correspondeBusca && correspondeFiltro
        }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                selectedTab = Screen.Members.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { paddingValues ->
        TelaComCarregamento(
            carregando = viewModel.carregando,
            mensagens = MensagensCarregamento.carregamentoMembros,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF0F0F0)),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "FluEJ",
                        fontWeight = FontWeight.Bold,
                    )

                    Text(text = "Gestão de membros")
                }

                BarraBusca(
                    texto = busca,
                    onTextoChange = { busca = it },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                )

                FiltrosMembros(
                    filtros = filtros,
                    filtroSelecionado = filtro,
                    onFiltroChange = { filtro = it },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    contentPadding =
                        PaddingValues(
                            horizontal = 12.dp,
                            vertical = 4.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(
                        items = membrosFiltrados,
                        key = { membro -> membro.id },
                    ) { membro ->
                        CardMembro(
                            membro = membro,
                            onClick = {
                                onMembroClick(membro)
                            },
                        )
                    }

                    if (membrosFiltrados.isEmpty() && !viewModel.carregando) {
                        item {
                            Text(
                                text = "Nenhum membro encontrado.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}
