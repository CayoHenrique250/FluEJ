package com.example.fluej.data.pontos

import com.example.fluej.data.PontosTempo
import com.example.fluej.data.supabase
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PontosPassivosCargo(
    val id: Long,
    val cargo: String,
    @SerialName("pontos_semanais")
    val pontosSemanais: Float,
)

class PontosPassivosRepository {
    suspend fun buscarCargos(): List<PontosPassivosCargo> =
        supabase.postgrest["pontos_passivos_cargos"]
            .select()
            .decodeList<PontosPassivosCargo>()
            .sortedBy { it.id }

    suspend fun salvarPontos(
        cargo: String,
        pontos: Float,
    ) {
        PontosTempo.paraMinutos(pontos)

        supabase.postgrest["pontos_passivos_cargos"].update({
            set("pontos_semanais", pontos)
        }) {
            filter {
                eq("cargo", cargo)
            }
        }
    }

    suspend fun salvarTodos(cargos: List<PontosPassivosCargo>) {
        cargos.forEach { cargo ->
            salvarPontos(cargo.cargo, cargo.pontosSemanais)
        }
    }

    suspend fun creditarPontosSemanais(): Int =
        supabase.postgrest
            .rpc("lancar_pontos_passivos_semana")
            .decodeAs<Int>()
}
