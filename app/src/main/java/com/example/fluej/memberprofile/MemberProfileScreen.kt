package com.example.fluej.memberprofile
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.formatarHoras
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.TelaComCarregamento
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val abas = listOf("Dados", "Pontuação", "Documentos", "Histórico")
private const val MAX_BYTES = 5L * 1024 * 1024

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberProfileScreen(
    memberId: String,
    viewModel: MemberProfileViewModel,
    onBack: () -> Unit,
    onNavigateBottomBar: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var aba by remember { mutableIntStateOf(0) }
    var docAberto by remember { mutableStateOf<String?>(null) }
    var mostrarDatasEncerramento by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var alvoDatePicker by remember { mutableStateOf<String?>(null) }
    var dataFimAtividades by remember { mutableStateOf("") }
    var dataEncerramento by remember { mutableStateOf("") }
    var arquivoUri by remember { mutableStateOf<Uri?>(null) }
    var arquivoNome by remember { mutableStateOf<String?>(null) }
    var arquivoPendenteSalvar by remember { mutableStateOf<java.io.File?>(null) }
    val salvarPdf =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf"),
        ) { destino ->
            val origem = arquivoPendenteSalvar
            if (destino != null && origem != null) {
                runCatching {
                    context.contentResolver.openOutputStream(destino)?.use { out ->
                        origem.inputStream().use { it.copyTo(out) }
                    }
                }.onSuccess { Toast.makeText(context, "PDF salvo.", Toast.LENGTH_SHORT).show() }
                    .onFailure { Toast.makeText(context, "Falha ao salvar.", Toast.LENGTH_LONG).show() }
            }
            arquivoPendenteSalvar = null
        }
    val escolherPdf =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            var nome: String? = null
            var tamanho = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val s = c.getColumnIndex(OpenableColumns.SIZE)
                    if (n >= 0) nome = c.getString(n)
                    if (s >= 0) tamanho = c.getLong(s)
                }
            }
            when {
                nome?.endsWith(".pdf", true) != true ->
                    Toast.makeText(context, "Selecione um arquivo PDF.", Toast.LENGTH_SHORT).show()
                tamanho > MAX_BYTES ->
                    Toast.makeText(context, "O PDF excede 5MB.", Toast.LENGTH_SHORT).show()
                else -> {
                    arquivoUri = uri
                    arquivoNome = nome
                }
            }
        }
    LaunchedEffect(memberId) {
        dataFimAtividades = ""
        dataEncerramento = ""
        viewModel.load(memberId)
    }
    LaunchedEffect(state.message, state.error) {
        (state.error ?: state.message)?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
        }
    }

    fun baixar(doc: MemberDocument) {
        scope.launch {
            runCatching { viewModel.download(context, doc) }
                .onSuccess {
                    arquivoPendenteSalvar = it
                    salvarPdf.launch(it.name)
                }
                .onFailure { Toast.makeText(context, it.message ?: "Falha no download", Toast.LENGTH_LONG).show() }
        }
    }

    fun enviar(doc: MemberDocument) {
        scope.launch {
            runCatching {
                val preparado = viewModel.prepararEmail(context, doc)
                composeDocumentEmail(context, preparado.draft, preparado.file)
            }.onFailure { Toast.makeText(context, it.message ?: "Falha ao preparar e-mail", Toast.LENGTH_LONG).show() }
        }
    }
    val perfil = state.profile
    val docs = perfil?.documentos.orEmpty()
    val podeGerir = perfil?.permissoes?.gerenciarDocumentos == true
    val podeBaixar = perfil?.permissoes?.baixarDocumentos == true
    Scaffold(
        bottomBar = {
            com.example.fluej.ui.components.BottomNavBar(
                selectedTab = Screen.Members.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { padding ->
        TelaComCarregamento(
            carregando = state.loading,
            mensagens = state.loadingMessages,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { if (docAberto != null) docAberto = null else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
                    }
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Default.Person, null, Modifier.size(30.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(perfil?.membro?.nome ?: "Membro", fontWeight = FontWeight.Bold)
                        Text(
                            perfil?.membro?.cargo ?: "—",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    val ativo = perfil?.membro?.ativo != false
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (ativo) Color(0xFF2E9E5B) else Color(0xFF9E9E9E)))
                    Spacer(Modifier.width(4.dp))
                    Text(if (ativo) "Ativo" else "Inativo", fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                }
                TabRow(selectedTabIndex = aba) {
                    abas.forEachIndexed { i, t ->
                        Tab(
                            selected = aba == i,
                            onClick = {
                                aba = i
                                docAberto = null
                            },
                            text = { Text(t, fontSize = 12.sp, maxLines = 1) },
                        )
                    }
                }
                Box(Modifier.weight(1f).padding(16.dp)) {
                    when (aba) {
                        0 -> AbaDados(perfil)
                        1 -> AbaPontuacao(state.performance)
                        2 -> {
                            val tipo = docAberto
                            if (tipo == null) {
                                AbaDocumentos(
                                    docs = docs,
                                    podeBaixar = podeBaixar,
                                    onAbrir = {
                                        docAberto = it
                                        arquivoUri = null
                                        arquivoNome = null
                                    },
                                    onBaixar = ::baixar,
                                )
                            } else {
                                DetalheTermo(
                                    tipo = tipo,
                                    ultimo = docs.filter { it.tipo == tipo }.maxByOrNull { it.version },
                                    podeGerir = podeGerir,
                                    podeBaixar = podeBaixar,
                                    arquivoNome = arquivoNome,
                                    onGerar = {
                                        if (tipo == "voluntariado") {
                                            viewModel.generate(memberId, tipo, GenerateDocumentRequest())
                                        } else {
                                            if (dataEncerramento.isBlank()) dataEncerramento = hojeIso()
                                            mostrarDatasEncerramento = true
                                        }
                                    },
                                    onBaixar = ::baixar,
                                    onEmail = ::enviar,
                                    onEscolher = { escolherPdf.launch("application/pdf") },
                                    onAnexar = {
                                        val uri = arquivoUri
                                        if (uri == null) {
                                            Toast.makeText(context, "Escolha um PDF.", Toast.LENGTH_SHORT).show()
                                        } else if (tipo == "encerramento" && dataEncerramento.isBlank()) {
                                            alvoDatePicker = "upload"
                                            mostrarDatePicker = true
                                        } else {
                                            viewModel.upload(
                                                context,
                                                memberId,
                                                tipo,
                                                uri,
                                                if (tipo == "encerramento") dataEncerramento else null,
                                            )
                                            arquivoUri = null
                                            arquivoNome = null
                                            docAberto = null
                                            if (tipo == "encerramento") {
                                                dataFimAtividades = ""
                                                dataEncerramento = ""
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        3 -> AbaHistorico(state.performance)
                    }
                }
            }
        }
    }
    if (mostrarDatasEncerramento) {
        EncerramentoDatesDialog(
            dataFimAtividades = dataFimAtividades,
            dataEncerramento = dataEncerramento,
            onSelecionarFimAtividades = {
                alvoDatePicker = "atividades"
                mostrarDatePicker = true
            },
            onSelecionarEncerramento = {
                alvoDatePicker = "encerramento"
                mostrarDatePicker = true
            },
            onDismiss = { mostrarDatasEncerramento = false },
            onConfirm = {
                viewModel.generate(
                    memberId,
                    "encerramento",
                    GenerateDocumentRequest(
                        dataFimAtividades = dataFimAtividades.ifBlank { null },
                        dataEncerramento = dataEncerramento,
                    ),
                )
                mostrarDatasEncerramento = false
            },
        )
    }

    if (mostrarDatePicker) {
        val target = alvoDatePicker
        val initialDate =
            when (target) {
                "atividades" -> dataFimAtividades
                "encerramento" -> dataEncerramento
                else -> dataEncerramento
            }
        CalendarDatePickerDialog(
            title =
                when (target) {
                    "atividades" -> "Último dia das atividades"
                    "encerramento" -> "Data de encerramento do termo"
                    else -> "Data efetiva do encerramento"
                },
            initialDateIso = initialDate,
            onDismiss = { mostrarDatePicker = false },
            onConfirm = { isoDate ->
                when (target) {
                    "atividades" -> dataFimAtividades = isoDate
                    "encerramento" -> dataEncerramento = isoDate
                    "upload" -> {
                        dataEncerramento = isoDate
                        arquivoUri?.let { uri ->
                            viewModel.upload(context, memberId, "encerramento", uri, isoDate)
                        }
                        arquivoUri = null
                        arquivoNome = null
                        docAberto = null
                    }
                }
                mostrarDatePicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EncerramentoDatesDialog(
    dataFimAtividades: String,
    dataEncerramento: String,
    onSelecionarFimAtividades: () -> Unit,
    onSelecionarEncerramento: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dados do encerramento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Selecione as datas que serão inseridas no termo. " +
                        "A data de assinatura será preenchida automaticamente com o dia atual.",
                )
                DateSelectionButton(
                    label = "Último dia das atividades",
                    value = dataFimAtividades,
                    helper = "Opcional. Se não informar, será usada a data de encerramento.",
                    onClick = onSelecionarFimAtividades,
                )
                DateSelectionButton(
                    label = "Data de encerramento do termo",
                    value = dataEncerramento,
                    helper = "Obrigatória. É a data da Cláusula 2ª.",
                    onClick = onSelecionarEncerramento,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = dataEncerramento.isNotBlank(),
            ) {
                Text("Gerar PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun DateSelectionButton(
    label: String,
    value: String,
    helper: String,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(
                text = value.takeIf { it.isNotBlank() }?.let(::formatDateBr) ?: "Selecionar data",
                color = if (value.isBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
            Text(helper, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarDatePickerDialog(
    title: String,
    initialDateIso: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val initialMillis =
        remember(initialDateIso) {
            parseIsoDateMillis(initialDateIso) ?: hojeUtcMillis()
        }
    val datePickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
        )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = datePickerState.selectedDateMillis != null,
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onConfirm(formatIsoDate(millis))
                    }
                },
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    ) {
        DatePicker(
            state = datePickerState,
            title = { Text(title, modifier = Modifier.padding(start = 24.dp, top = 16.dp)) },
            showModeToggle = false,
        )
    }
}

private fun hojeIso(): String = formatIsoDate(hojeUtcMillis())

private fun hojeUtcMillis(): Long {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

private fun parseIsoDateMillis(value: String?): Long? {
    if (value.isNullOrBlank() || !Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(value)?.time
    }.getOrNull()
}

private fun formatIsoDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

private fun formatDateBr(isoDate: String): String {
    val millis = parseIsoDateMillis(isoDate) ?: return isoDate
    return SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

@Composable
private fun Secao(
    titulo: String,
    linhas: List<Pair<String, String?>>,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, fontWeight = FontWeight.Bold)
            HorizontalDivider()
            linhas.forEach { (k, v) ->
                Row {
                    Text(k, Modifier.weight(0.45f), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(v?.takeIf { it.isNotBlank() } ?: "—", Modifier.weight(0.55f), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun AbaDados(p: MemberProfileResponse?) {
    val d = p?.dadosPessoais

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Secao(
                "Dados pessoais",
                listOf(
                    "Nome completo:" to (d?.nome ?: p?.membro?.nome),
                    "CPF:" to d?.cpf,
                    "RG:" to d?.rg,
                    "Data de nascimento:" to d?.dataNascimento,
                    "Nacionalidade:" to d?.nacionalidade,
                    "Estado civil:" to d?.estadoCivil,
                    "Profissão:" to d?.profissao,
                    "E-mail:" to (d?.email ?: p?.membro?.email),
                    "Telefone:" to (d?.telefone ?: p?.membro?.telefone),
                    "Endereço:" to d?.endereco,
                ),
            )
        }
        item {
            Secao(
                "Vínculo com a Starti",
                listOf(
                    "Cargo:" to p?.membro?.cargo,
                    "Setor:" to p?.membro?.setor,
                    "Início do voluntariado:" to d?.dataInicioVoluntariado,
                ),
            )
        }
    }
}

@Composable
private fun Cartao(
    valor: String,
    rotulo: String,
    modifier: Modifier,
) {
    OutlinedCard(modifier) {
        Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(rotulo, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AbaPontuacao(perf: MemberPerformanceResponse?) {
    val ativos = perf?.pontosAtivos ?: 0f
    val passivos = perf?.pontosPassivos ?: 0f
    val total = perf?.totalPontos ?: PontosTempo.somar(listOf(ativos, passivos))
    val horas = formatarHoras(perf?.totalHoras ?: PontosTempo.horasDecimais(total))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("PONTUAÇÃO", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cartao(PontosTempo.formatar(ativos), "Pontos ativos (H.MM)", Modifier.weight(1f))
            Cartao(PontosTempo.formatar(passivos), "Pontos passivos (H.MM)", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cartao(PontosTempo.formatar(total), "Total (H.MM)", Modifier.weight(1f))
            Cartao(horas, "Horas acumuladas", Modifier.weight(1f))
        }
        Text(
            "Pontos ativos vêm de tarefas e entregas. Pontos passivos vêm da ocupação de cargos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AbaDocumentos(
    docs: List<MemberDocument>,
    podeBaixar: Boolean,
    onAbrir: (String) -> Unit,
    onBaixar: (MemberDocument) -> Unit,
) {
    val itens = listOf("voluntariado" to "Termo de voluntariado", "encerramento" to "Termo de encerramento")
    val anexados = docs.filter { it.uploadedAt != null }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("DOCUMENTOS", fontWeight = FontWeight.Bold) }
        items(itens) { (tipo, titulo) ->
            val anexado = docs.any { it.tipo == tipo && it.uploadedAt != null }
            OutlinedCard(Modifier.fillMaxWidth().clickable { onAbrir(tipo) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(titulo, fontWeight = FontWeight.SemiBold)
                        Text(if (anexado) "Anexado" else "Pendente", fontSize = 12.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                }
            }
        }
        if (podeBaixar && anexados.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("BAIXAR DOCUMENTOS ANEXADOS", fontWeight = FontWeight.Bold)
            }
            items(anexados) { d ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (d.tipo == "voluntariado") "Termo de voluntariado" else "Termo de encerramento",
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text("Anexado em: ${d.uploadedAt?.take(10) ?: "—"}", fontSize = 11.sp)
                        }
                        TextButton(onClick = { onBaixar(d) }) { Text("⬇ Baixar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalheTermo(
    tipo: String,
    ultimo: MemberDocument?,
    podeGerir: Boolean,
    podeBaixar: Boolean,
    arquivoNome: String?,
    onGerar: () -> Unit,
    onBaixar: (MemberDocument) -> Unit,
    onEmail: (MemberDocument) -> Unit,
    onEscolher: () -> Unit,
    onAnexar: () -> Unit,
) {
    val nome = if (tipo == "voluntariado") "Termo de voluntariado" else "Termo de encerramento"
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item { Text(nome, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth()) }
        if (podeGerir) {
            item {
                OutlinedButton(onClick = onGerar, Modifier.fillMaxWidth()) {
                    Text("GERAR ${nome.uppercase()} PARA ASSINATURA", textAlign = TextAlign.Center, fontSize = 12.sp)
                }
            }
        }
        if (ultimo != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (podeBaixar) {
                        OutlinedButton(
                            onClick = { onBaixar(ultimo) },
                            Modifier.weight(1f),
                        ) { Text("⬇ Baixar", fontSize = 12.sp) }
                    }
                    if (podeGerir) {
                        OutlinedButton(
                            onClick = { onEmail(ultimo) },
                            Modifier.weight(1f),
                        ) { Text("✉ Enviar e-mail", fontSize = 12.sp) }
                    }
                }
            }
        }
        if (podeGerir) {
            item { Text("Arquivo", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth()) }
            item {
                OutlinedButton(onClick = onEscolher, Modifier.fillMaxWidth()) { Text(arquivoNome ?: "Escolher arquivo") }
                Text("PDF (Máx. 5MB)", fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
            item {
                Button(
                    onClick = onAnexar,
                    Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E1E)),
                ) { Text("Anexar") }
            }
        }
    }
}

@Composable
private fun AbaHistorico(perf: MemberPerformanceResponse?) {
    val meses = perf?.pontosPorMes.orEmpty().reversed()
    Column {
        Text("Histórico", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (meses.isEmpty()) Text("Sem lançamentos.", fontSize = 13.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(meses) { m ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 6.dp).size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.outline))
                    Spacer(Modifier.width(10.dp))
                    OutlinedCard(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "Ativos ${PontosTempo.formatar(m.pontosAtivos)} · Passivos ${PontosTempo.formatar(m.pontosPassivos)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text("Total ${PontosTempo.formatar(m.pontos)} H.MM · ${m.mes}", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
