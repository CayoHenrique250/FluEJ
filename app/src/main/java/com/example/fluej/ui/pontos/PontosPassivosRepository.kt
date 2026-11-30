package com.example.fluej.data.pontos

import com.example.fluej.data.supabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PontosPassivosCargo(
    val id: Long,
    val cargo: String,

    @SerialName("pontos_semanais")
    val pontosSemanais: Int
)

class PontosPassivosRepository {

    suspend fun buscarCargos(): List<PontosPassivosCargo> {
        return supabaseClient
            .from("pontos_passivos_cargos")
            .select()
            .decodeList<PontosPassivosCargo>()
            .sortedBy { it.id }
    }

    suspend fun salvarPontos(
        cargo: String,
        pontos: Int
    ) {
        require(pontos >= 0) {
            "A pontuação não pode ser negativa."
        }

        supabaseClient
            .from("pontos_passivos_cargos")
            .update({
                set("pontos_semanais", pontos)
            }) {
                filter {
                    eq("cargo", cargo)
                }
            }
    }

    suspend fun salvarTodos(
        cargos: List<PontosPassivosCargo>
    ) {
        cargos.forEach { item ->
            salvarPontos(
                cargo = item.cargo,
                pontos = item.pontosSemanais
            )
        }
    }

    suspend fun creditarPontosSemanais(): Int {
        return supabaseClient
            .postgrest
            .rpc("lancar_pontos_passivos_semana")
            .decodeAs<Int>()
    }
}