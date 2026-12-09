package com.example.fluej.ui.membro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
public fun DownloadDocumentCard (document: Document) {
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