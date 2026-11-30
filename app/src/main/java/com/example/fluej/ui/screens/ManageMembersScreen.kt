package com.example.fluej.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
                IconButton(onClick = onBack) {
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
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.Transparent,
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
                verticalAlignment = Alignment.Top,
            ) {
                page -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 12.dp)
                ) {
                    when (page) {
                        0 -> PersonalDataTab()
                        1 -> PersonalDataTab()
                        2 -> ScoreTab(scoresList = statsList)
                        3 -> PointsHistoryTab(pointsHistoryList = pointsHistoryList)
                        else -> PersonalDataTab()
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalDataTab () {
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

data class PointsHistoryItem(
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
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageMembersScreenPreview() {
    FluEJTheme { ManageMembersScreen(onNavigateBottomBar = {}) }
}