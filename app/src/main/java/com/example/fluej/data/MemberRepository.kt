package com.example.fluej.data

import android.util.Log
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException

class MemberRepository(
    private val memberDao: MemberDao,
) {
    suspend fun getMembrosLocais(): List<Member> = memberDao.getAllMembers()

    suspend fun adicionarMembro(member: Member) {
        try {
            supabase.postgrest["members"].upsert(member)

            memberDao.insertMember(member.copy(isSynced = true))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "SupabaseErro",
                "Falha ao criar o membro ${member.id} em public.members: ${e.message}",
                e,
            )
            throw IllegalStateException(
                "Não foi possível salvar o cadastro principal em public.members. " +
                    "Os dados pessoais não foram enviados para evitar erro de vínculo. " +
                    "Detalhe retornado pelo Supabase: ${e.message ?: "erro não informado"}",
                e,
            )
        }
    }

    suspend fun sincronizarPendentes() {
        memberDao.getMembrosNaoSincronizados().forEach { member ->
            enviarParaSupabase(member)
        }
    }

    suspend fun baixarDoSupabase() {
        try {
            val remotos =
                supabase
                    .postgrest["members"]
                    .select()
                    .decodeList<Member>()

            val pendentes =
                memberDao
                    .getMembrosNaoSincronizados()
                    .map { it.id }
                    .toSet()

            memberDao.insertAll(
                remotos
                    .filter { it.id !in pendentes }
                    .map { it.copy(isSynced = true) },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("SupabaseErro", "Falha ao baixar membros: ${e.message}", e)
        }
    }

    suspend fun atualizarSituacao(
        membro: Member,
        ativo: Boolean,
    ): Boolean {
        val atualizado = membro.copy(ativo = ativo, isSynced = false)
        memberDao.updateMember(atualizado)
        return enviarParaSupabase(atualizado)
    }

    suspend fun definirAtivo(
        member: Member,
        ativo: Boolean,
    ) {
        atualizarSituacao(member, ativo)
    }

    private suspend fun enviarParaSupabase(member: Member): Boolean {
        return try {
            supabase.postgrest["members"].upsert(member)
            memberDao.updateMember(member.copy(isSynced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("SupabaseErro", "Falha ao enviar ${member.nome}: ${e.message}", e)
            false
        }
    }
}
