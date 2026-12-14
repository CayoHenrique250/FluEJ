package com.example.fluej.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fluej.data.PontosTempo
import com.example.fluej.ui.theme.CardBackground
import com.example.fluej.ui.theme.GrayBorder
import com.example.fluej.ui.theme.PrimaryDark
import com.example.fluej.ui.theme.TextPrimary

/**
 * Item compartilhado dos rankings dos dashboards.
 * A faixa cinza indica a proporção das horas do membro em relação
 * ao maior total do ranking. Os valores H.MM são comparados em minutos.
 */
@Composable
fun RankingHorasItem(
    nome: String,
    pontosHMM: Float,
    maximoMinutos: Long,
    modifier: Modifier = Modifier,
) {
    val minutos = PontosTempo.paraMinutos(pontosHMM.coerceAtLeast(0f))
    val fracao =
        if (maximoMinutos > 0L) {
            (minutos.toFloat() / maximoMinutos.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, GrayBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (fracao > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fracao)
                        .fillMaxHeight()
                        .background(GrayBorder, RoundedCornerShape(50)),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(PrimaryDark, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar de $nome",
                        tint = CardBackground,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = nome,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = PontosTempo.formatarDuracao(pontosHMM.coerceAtLeast(0f)),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}
