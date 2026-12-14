package com.example.fluej.ui.pontos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.PontosTempo
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.MensagensCarregamento
import com.example.fluej.ui.components.TelaComCarregamento
import com.example.fluej.ui.theme.CardBackground
import com.example.fluej.ui.theme.PrimaryDark
import com.example.fluej.ui.viewmodels.PontosPassivosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPontosScreen(
    onBack: () -> Unit = {},
    onNavigateBottomBar: (String) -> Unit = {},
    viewModel: PontosPassivosViewModel = viewModel(),
) {
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    LaunchedEffect(viewModel.mensagem, viewModel.erro) {
        val texto = viewModel.erro ?: viewModel.mensagem
        if (!texto.isNullOrBlank()) {
            snackbarHost.showSnackbar(texto)
            viewModel.limparMensagens()
        }
    }

    val carregando = viewModel.carregando || viewModel.salvando || viewModel.creditando

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        bottomBar = {
            BottomNavBar(
                selectedTab = Screen.Pontos.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { padding ->
        TelaComCarregamento(
            carregando = carregando,
            mensagens =
                when {
                    viewModel.salvando -> MensagensCarregamento.salvandoPontosPassivos
                    viewModel.creditando -> MensagensCarregamento.creditandoPontosPassivos
                    else -> MensagensCarregamento.carregandoPontosPassivos
                },
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Pontuação passiva",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Configure a duração semanal atribuída a cada cargo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = PrimaryDark,
                        )
                        Column {
                            Text("Formato H.MM", fontWeight = FontWeight.SemiBold)
                            Text(
                                "1.30 = 1 hora e 30 minutos. Os minutos devem ficar entre 00 e 59.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Cargos cadastrados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${viewModel.cargos.size} cargos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(8.dp))

                if (viewModel.erro != null && viewModel.cargos.isEmpty() && !viewModel.carregando) {
                    Text(
                        viewModel.erro.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = { viewModel.carregar() }) {
                        Text("Tentar novamente")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(viewModel.cargos, key = { it.id }) { cargo ->
                            val texto = viewModel.valoresEditados[cargo.cargo].orEmpty()
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CardBackground),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = PrimaryDark,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                cargo.cargo,
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.bodyLarge,
                                            )
                                            Text(
                                                "Crédito passivo por semana",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = texto,
                                        onValueChange = { viewModel.alterarValor(cargo.cargo, it) },
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .onFocusChanged { foco ->
                                                    if (!foco.isFocused && texto.isNotBlank()) {
                                                        val normalizado = PontosTempo.normalizarEntrada(texto)
                                                        if (normalizado != null) {
                                                            viewModel.alterarValor(cargo.cargo, normalizado)
                                                        }
                                                    }
                                                },
                                        enabled = !viewModel.salvando && !viewModel.creditando,
                                        singleLine = true,
                                        label = { Text("Duração semanal (H.MM)") },
                                        placeholder = { Text("Ex.: 1.30") },
                                        supportingText = { Text("1.30 representa 1 hora e 30 minutos") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Os pontos passivos são gerados pela ocupação do cargo, não por tarefas ou entregas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    Button(
                        onClick = { viewModel.salvar() },
                        enabled = !carregando && viewModel.cargos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark),
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Salvar configurações")
                    }

                    Button(
                        onClick = { viewModel.creditarSemana() },
                        enabled = !carregando && viewModel.cargos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Gerar pontos passivos desta semana")
                    }
                }
            }
        }
    }
}
