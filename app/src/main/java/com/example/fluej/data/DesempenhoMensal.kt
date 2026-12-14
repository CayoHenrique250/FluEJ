package com.example.fluej.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "desempenho_mensal")
data class DesempenhoMensal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mes: String,
    val ordem: Int,
    val pontos: Float,
    val horas: Double,
    val membrosAtivos: Int,
    val projetosAtivos: Int,
)
