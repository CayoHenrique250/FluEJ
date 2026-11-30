package com.example.fluej.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluej.navigation.Screen
import com.example.fluej.ui.components.BottomNavBar
import com.example.fluej.ui.components.StatCard
import com.example.fluej.ui.theme.FluEJTheme
import kotlinx.coroutines.launch

@Composable
fun ManageMembersScreen(
    onBack: () -> Unit = {},
    onNavigateBottomBar: (String) -> Unit = {}
) {
    val active = true
    val tabs = listOf("Dados", "Pontuação", "Documentos", "Histórico")
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val selectedTabIndex = remember { derivedStateOf { pagerState.currentPage } }
    val selectedDocumentId = rememberSaveable { mutableStateOf<Int?>(null) }
    val isDocumentOpen = pagerState.currentPage == 2 && selectedDocumentId.value != null
    val statsList = listOf(
        ScoreItem( rotulo = "Pontos ativos", valor = "150" ),
        ScoreItem( rotulo = "Pontos passivos", valor = "40" ),
        ScoreItem( rotulo = "Total de pontos", valor = "190" ),
        ScoreItem( rotulo = "Horas acumuladas", valor = "16h" )
    )
    val pointsHistoryList = listOf(
        PointsHistoryItem(
            id = 1,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 2,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 3,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 4,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 5,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 6,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        ),
        PointsHistoryItem(
            id = 7,
            points = 20,
            reason = "Projeto xxxx",
            date = "15/08/2026"
        )
    )
    val documentsList = listOf(
        Document(
            id = 1,
            title = "Termo de voluntariado",
            attached = true,
            attachedBy = "Julinho Caca",
            attachedAt = "13/08/2026"
        ),
        Document(
            id = 2, title = "Termo de encerramento", attached = false
        )
    )

    BackHandler(enabled = isDocumentOpen) {
        selectedDocumentId.value = null
    }

    Scaffold(
       bottomBar = {
           BottomNavBar(
               selectedTab = Screen.ManageMembersScreen.route,
               onNavigate = onNavigateBottomBar
           )
       }
    ) {
        padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.White)
                    .drawBehind {
                        drawLine(
                            color = Color(0xFFF0F0F0),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = {
                    if (isDocumentOpen) {
                        selectedDocumentId.value = null
                    } else { onBack() }
                }) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Botão de retorno",
                        modifier = Modifier.size(40.dp),
                        tint = Color.Gray
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Avatar de Anninha Clarinha",
                        modifier = Modifier.size(60.dp),
                        tint = Color.Black
                    )
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text("Anninha Clarinha", fontWeight = FontWeight.Bold)
                        Text("Gestor(a) RH", fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.width(40.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = "Usuário " + if (active) "ativo" else "inativo",
                        modifier = Modifier.size(12.dp),
                        tint = if (active) Color(0xFF00BF63) else Color.Red
                    )
                    Text(if (active) "Ativo" else "Inativo", fontSize = 14.sp)
                }
                Spacer(Modifier.width(40.dp))
            }
            SecondaryTabRow (
                selectedTabIndex = selectedTabIndex.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White),
                containerColor = Color.Transparent,
                indicator = { TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(
                        selectedTabIndex.value
                    ),
                    height = 2.dp
                ) }
            ) {
                tabs.forEachIndexed { index, tabName -> Tab(
                    modifier = Modifier
                        .height(height = 40.dp)
                        .background(Color.Transparent)
                        .padding(all = 0.dp),
                    selected = selectedTabIndex.value == index,
                    onClick = { coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    } },
                    text = { Text(
                        tabName,
                        fontSize = 11.sp,
                        fontWeight =
                            if (selectedTabIndex.value == index)
                                FontWeight.Bold
                                else FontWeight.Normal,
                        overflow = TextOverflow.Ellipsis
                    ) },
                ) }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.Top
            ) {
                page -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 12.dp)
                ) {
                    when (page) {
                        0 -> PersonalDataTab()
                        1 -> ScoreTab(scoresList = statsList)
                        2 -> {
                            val selectedDocument = documentsList.find {
                                it.id == selectedDocumentId.value
                            }

                            if (selectedDocument == null) {
                                DocumentsTab(
                                    documents = documentsList,
                                    setDocumentId = { id -> selectedDocumentId.value = id }
                                )
                            } else {
                                DocumentPage(document = selectedDocument)
                            }
                        }
                        3 -> PointsHistoryTab(pointsHistoryList = pointsHistoryList)
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalDataTab () {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PersonalDataBox(
            title = "Dados pessoais"
        ) {
            PersonalDataRow(title = "CPF:", value = "000.000.000-00")
            PersonalDataRow(title = "Data de nascimento:", value = "13/04/2004")
            PersonalDataRow(title = "E-mail:", value = "anninhapancadao@gmail.com")
            PersonalDataRow(title = "Telefone:", value = "(82) 9 9999-9999")
        }
        PersonalDataBox(
            title = "Cargo e setor"
        ) {
            PersonalDataRow(title = "Cargo:", value = "Gestor(a) de RH")
            PersonalDataRow(title = "Setor:", value = "RH")
        }
    }
}

data class ScoreItem(
    val rotulo: String,
    val valor: String
);

@Composable
fun ScoreTab (
    scoresList: List<ScoreItem>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TabPageTitle(title = "PONTUAÇÃO")
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            gridItems(
                items = scoresList,
                key = { it.rotulo }
            ) {
                stat -> StatCard(
                    valor = stat.valor,
                    rotulo = stat.rotulo,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private data class Document(
    val id: Int,
    val title: String,
    val attached: Boolean = false,
    val attachedBy: String? = null,
    val attachedAt: String? = null
)

@Composable
private fun DocumentsTab (documents: List<Document>, setDocumentId: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TabPageTitle(title = "DOCUMENTOS")
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = documents,
                    key = { it.title }
                ) { item -> DocumentCard(
                    document = item,
                    setDocumentId = { id -> setDocumentId(id) }
                ) }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TabPageTitle(title = "BAIXAR DOCUMENTOS ANEXADOS")
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = documents.filter(Document::attached),
                    key = { it.title }
                ) { item -> DownloadDocumentCard(document = item) }
            }
        }
    }
}

@Composable
private fun DocumentCard (document: Document, setDocumentId: (Int) -> Unit) {
    Button (
        onClick = { setDocumentId(document.id) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(width = 1.dp, color = Color.Gray),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        colors = ButtonColors(
            containerColor = Color.White,
            contentColor = Color.Black,
            disabledContentColor = Color.Gray,
            disabledContainerColor = Color.LightGray
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column (
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = document.title,
                    fontWeight = FontWeight.Bold)
                Row (horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.IosShare,
                        contentDescription = "Ícone de compartilhamento do iOS",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (document.attached) "Anexado" else "Pendente",
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
            Image(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ícone de seta para a direita",
                modifier = Modifier
                    .height(32.dp)
                    .width(12.dp),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(color = Color.LightGray)
            )
        }
    }
}

@Composable
private fun DownloadDocumentCard (document: Document) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .background(color = Color.White)
            .border(
                border = BorderStroke(1.dp, Color.Gray),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Description,
            contentDescription = "Ícone de documento",
            modifier = Modifier.size(32.dp)
        )
        Column (verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = document.title,
                fontWeight = FontWeight.Bold
            )
            Column (
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text(
                    text = "Anexado por ${document.attachedBy}",
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = "Anexado em ${document.attachedAt}",
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = {}
        ) {
            Icon(
                imageVector = Icons.Outlined.Download,
                contentDescription = "Ícone de download",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun DocumentPage (document: Document) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            TabPageTitle(document.title)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp)
                    .border(
                        border = BorderStroke(1.dp, Color.Gray),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .background(color = Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription =
                            "Baixar documento \"${document.title}\"",
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(
                    text = "Baixar ${document.title} para assinatura".uppercase(),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column (
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            TabPageTitle("Arquivo")
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                border = BorderStroke(1.dp, Color.Gray),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    disabledContentColor = Color.Gray,
                    disabledContainerColor = Color.LightGray
                ),
                contentPadding = PaddingValues(
                    horizontal = 16.dp, vertical = 12.dp
                )
            ) {
                Row (
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Ícone de pasta",
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Escolher arquivo",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
            Text(
                text = "PDF (Máx. 5MB)",
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(start = 32.dp)
            )
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 60.dp, vertical = 40.dp),
                border = BorderStroke(1.dp, Color.Gray),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White,
                    disabledContentColor = Color.LightGray,
                    disabledContainerColor = Color.DarkGray
                ),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text(
                    text = "Anexar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class PointsHistoryItem(
    val id: Int,
    val points: Int,
    val reason: String,
    val date: String
)

@Composable
private fun PointsHistoryTab(
    pointsHistoryList: List<PointsHistoryItem>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TabPageTitle(title = "HISTÓRICO")
        LazyColumn {
            items(
                items = pointsHistoryList,
                key = { "${it.id} - ${it.date} - ${it.reason} - ${it.points} pts" }
            ) {
                item -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp)
                        .drawWithContent {
                            drawContent()
                            drawLine(
                                color = Color.Gray,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = 4.dp.toPx()
                            )
                            drawCircle(
                                color = Color.LightGray,
                                radius = 40f,
                                center = Offset(x = 0f, y = size.height / 2)
                            )
                        }
                        .border(border = BorderStroke(1.dp, Color.LightGray))
                        .padding(start = 32.dp, top = 12.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = "+ ${item.points} pts",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.reason
                    )
                    Text(
                        text = item.date,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonalDataBox(
    title: String,
    dataRows: @Composable () -> Unit
) {
        Column(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = Color.LightGray,
                    shape = RoundedCornerShape(size = 16.dp)
                )
                .padding(all = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(
                            color = Color.LightGray,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    },
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                )
                IconButton (
                    onClick = {},
                    modifier = Modifier
                        .size(24.dp)
                        .padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Editar dados pessoais",
                        modifier = Modifier
                            .size(24.dp)
                            .padding(all = 0.dp),
                        tint = Color.Black
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 8.dp, bottom = 8.dp)
            ) {
                dataRows()
            }
        }
}

@Composable
private fun PersonalDataRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
private fun TabPageTitle(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = Color.LightGray,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageMembersScreenPreview() {
    FluEJTheme { ManageMembersScreen(onNavigateBottomBar = {}) }
}