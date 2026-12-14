package com.example.fluej.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.Options
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.MensagensCarregamento
import com.example.fluej.ui.components.TelaComCarregamento
import com.example.fluej.ui.theme.*
import com.example.fluej.ui.viewmodels.RegisterMemberViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val estadosCivis =
    listOf(
        "Solteiro(a)",
        "Casado(a)",
        "União estável",
        "Divorciado(a)",
        "Separado(a)",
        "Viúvo(a)",
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterMemberScreen(
    onBack: () -> Unit,
    onNavigateBottomBar: (String) -> Unit,
    viewModel: RegisterMemberViewModel = viewModel(),
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val cargoOptions = Options.cargos
    val setorOptions = Options.setores

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("FluEJ", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Gestão de membros", fontSize = 14.sp, color = TextSecondary)
                    }
                },
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = Screen.RegisterMember.route,
                onNavigate = onNavigateBottomBar,
            )
        },
    ) { paddingValues ->
        TelaComCarregamento(
            carregando = viewModel.carregandoInicial || viewModel.salvando,
            mensagens = MensagensCarregamento.cadastroMembro,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "CADASTRAR MEMBRO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                )

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, GrayBorder, RoundedCornerShape(24.dp)),
                ) {
                    listOf("Dados pessoais", "Dados complementares", "Cargo/setor").forEachIndexed { index, title ->
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (selectedTab == index) PrimaryDark else Color.Transparent)
                                    .clickable { selectedTab = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = title,
                                color = if (selectedTab == index) Color.White else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (!viewModel.erro.isNullOrBlank()) {
                    Text(
                        text = viewModel.erro.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                when (selectedTab) {
                    0 -> {
                        CustomTextField(
                            label = "Nome completo *",
                            value = viewModel.nome,
                            onValueChange = { viewModel.nome = it },
                        )
                        CustomTextField(
                            label = "CPF *",
                            value = viewModel.cpf,
                            onValueChange = { viewModel.cpf = it.filter(Char::isDigit).take(11) },
                            placeholder = "000.000.000-00",
                            keyboardType = KeyboardType.Number,
                            visualTransformation = CpfVisualTransformation(),
                        )
                        DatePickerField(
                            label = "Data de nascimento *",
                            selectedDate = viewModel.dataNascimento,
                            onDateSelected = { viewModel.dataNascimento = it },
                        )
                        CustomTextField(
                            label = "E-mail institucional *",
                            value = viewModel.email,
                            onValueChange = { viewModel.email = it.trim() },
                            keyboardType = KeyboardType.Email,
                        )
                        CustomTextField(
                            label = "Telefone *",
                            value = viewModel.telefone,
                            onValueChange = { viewModel.telefone = it.filter(Char::isDigit).take(11) },
                            placeholder = "(00) 00000-0000",
                            keyboardType = KeyboardType.Phone,
                            visualTransformation = PhoneVisualTransformation(),
                        )
                        Button(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark),
                        ) {
                            Text("Próximo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    1 -> {
                        CustomTextField(
                            label = "RG *",
                            value = viewModel.rg,
                            onValueChange = { viewModel.rg = it.uppercase(Locale("pt", "BR")).take(20) },
                            placeholder = "Número do RG",
                        )
                        CustomTextField(
                            label = "Nacionalidade *",
                            value = viewModel.nacionalidade,
                            onValueChange = { viewModel.nacionalidade = it },
                            placeholder = "Ex.: brasileira",
                        )
                        DropdownSelectField(
                            label = "Estado civil *",
                            selectedValue = viewModel.estadoCivil,
                            options = estadosCivis,
                            placeholder = "Selecione o estado civil",
                            onOptionSelected = { viewModel.estadoCivil = it },
                        )
                        CustomTextField(
                            label = "Profissão *",
                            value = viewModel.profissao,
                            onValueChange = { viewModel.profissao = it },
                            placeholder = "Ex.: estudante",
                        )
                        CustomTextField(
                            label = "Endereço completo *",
                            value = viewModel.endereco,
                            onValueChange = { viewModel.endereco = it },
                            placeholder = "Rua, número, complemento, bairro, cidade/UF e CEP",
                            singleLine = false,
                            maxLines = 3,
                        )
                        DatePickerField(
                            label = "Data de início do voluntariado *",
                            selectedDate = viewModel.dataInicioVoluntariado,
                            onDateSelected = { viewModel.dataInicioVoluntariado = it },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                            ) { Text("Voltar") }
                            Button(
                                onClick = { selectedTab = 2 },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark),
                            ) { Text("Próximo", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }

                    else -> {
                        DropdownSelectField(
                            label = "Cargo *",
                            selectedValue = viewModel.cargo,
                            options = cargoOptions,
                            placeholder = "Selecione o cargo",
                            onOptionSelected = { viewModel.cargo = it },
                        )
                        DropdownSelectField(
                            label = "Setor *",
                            selectedValue = viewModel.setor,
                            options = setorOptions,
                            placeholder = "Selecione o setor",
                            onOptionSelected = { viewModel.setor = it },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                            ) { Text("Voltar") }
                            Button(
                                onClick = {
                                    viewModel.saveMember {
                                        onBack()
                                    }
                                },
                                enabled = !viewModel.salvando,
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark),
                            ) {
                                Text(
                                    if (viewModel.salvando) "Salvando..." else "Salvar membro",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    maxLines: Int = 1,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            maxLines = maxLines,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(placeholder, color = TextSecondary) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedBorderColor = GrayBorder,
                    unfocusedBorderColor = GrayBorder,
                ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    Column(Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedDate,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("DD/MM/AAAA", color = TextSecondary) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Calendário", tint = TextSecondary)
                    }
                },
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedBorderColor = GrayBorder,
                        unfocusedBorderColor = GrayBorder,
                    ),
            )
            Box(Modifier.matchParentSize().clickable { showDatePicker = true })
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis -> onDateSelected(formatMillisToDate(millis)) }
                    showDatePicker = false
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelectField(
    label: String,
    selectedValue: String,
    options: List<String>,
    placeholder: String,
    onOptionSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(placeholder, color = TextSecondary) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                shape = RoundedCornerShape(12.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedBorderColor = GrayBorder,
                        unfocusedBorderColor = GrayBorder,
                    ),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(CardBackground),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = TextPrimary) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

class CpfVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.take(11)
        val formatted =
            buildString {
                digits.forEachIndexed { index, char ->
                    append(char)
                    if (index == 2 || index == 5) append('.')
                    if (index == 8) append('-')
                }
            }
        val mapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int =
                    when {
                        offset <= 3 -> offset
                        offset <= 6 -> offset + 1
                        offset <= 9 -> offset + 2
                        else -> (offset + 3).coerceAtMost(formatted.length)
                    }

                override fun transformedToOriginal(offset: Int): Int =
                    when {
                        offset <= 3 -> offset
                        offset <= 7 -> offset - 1
                        offset <= 11 -> offset - 2
                        else -> (offset - 3).coerceAtMost(digits.length)
                    }
            }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.take(11)
        val formatted =
            buildString {
                digits.forEachIndexed { index, char ->
                    if (index == 0) append('(')
                    append(char)
                    if (index == 1) append(") ")
                    if (index == 6) append('-')
                }
            }
        val mapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int =
                    when {
                        offset <= 0 -> 0
                        offset == 1 -> 2
                        offset <= 6 -> offset + 3
                        else -> (offset + 4).coerceAtMost(formatted.length)
                    }

                override fun transformedToOriginal(offset: Int): Int =
                    when {
                        offset <= 1 -> 0
                        offset <= 2 -> 1
                        offset <= 4 -> 2
                        offset <= 9 -> offset - 3
                        offset <= 10 -> 6
                        else -> (offset - 4).coerceAtMost(digits.length)
                    }
            }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

fun formatCpf(raw: String): String {
    val digits = raw.filter(Char::isDigit).take(11)
    return buildString {
        digits.forEachIndexed { index, char ->
            append(char)
            if (index == 2 || index == 5) append('.')
            if (index == 8) append('-')
        }
    }
}

fun formatPhone(raw: String): String {
    val digits = raw.filter(Char::isDigit).take(11)
    return buildString {
        digits.forEachIndexed { index, char ->
            if (index == 0) append('(')
            append(char)
            if (index == 1) append(") ")
            if (index == 6) append('-')
        }
    }
}

fun formatMillisToDate(millis: Long): String {
    val formatter =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    return formatter.format(Date(millis))
}
