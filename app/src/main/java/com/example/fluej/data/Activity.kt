package com.example.fluej.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.UUID

@Serializable
@Entity(tableName = "atividades")
data class Activity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @SerialName("member_id")
    val memberId: String,
    val data: String,
    val pontos: Float = 0f,
    val descricao: String = "",
    @SerialName("project_id")
    val projectId: String? = null,
    @SerialName("tipo_pontuacao")
    @ColumnInfo(defaultValue = "'ATIVO'")
    val tipoPontuacao: String = TIPO_ATIVO,
    @Transient
    val isSynced: Boolean = false,
) {
    val horas: Double
        get() = PontosTempo.horasDecimais(pontos)

    val minutos: Long
        get() = PontosTempo.paraMinutos(pontos)

    companion object {
        const val TIPO_ATIVO = "ATIVO"
        const val TIPO_PASSIVO = "PASSIVO"
    }
}
