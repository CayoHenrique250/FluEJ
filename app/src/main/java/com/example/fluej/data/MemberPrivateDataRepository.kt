package com.example.fluej.data

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MemberPrivateDataPayload(
    @SerialName("member_id") val memberId: String,
    val nome: String,
    val email: String,
    val telefone: String,
    @SerialName("data_nascimento") val dataNascimento: String,
    val cpf: String,
    val rg: String,
    val nacionalidade: String,
    @SerialName("estado_civil") val estadoCivil: String,
    val profissao: String,
    val endereco: String,
    @SerialName("data_inicio_voluntariado") val dataInicioVoluntariado: String,
)

class MemberPrivateDataRepository {
    suspend fun salvar(payload: MemberPrivateDataPayload) {
        require(payload.memberId.isNotBlank()) {
            "O identificador do membro está vazio. Não é possível salvar os dados pessoais."
        }

        try {
            supabase.postgrest["member_private_data"].upsert(payload)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException(
                "O cadastro principal foi salvo, mas os dados complementares não foram " +
                    "gravados em member_private_data. Verifique a política RLS, as colunas " +
                    "e o vínculo member_id. Detalhe: ${e.message ?: "erro não informado"}",
                e,
            )
        }
    }
}
