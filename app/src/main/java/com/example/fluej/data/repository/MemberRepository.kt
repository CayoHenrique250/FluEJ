package com.example.fluej.data.repository

import android.util.Log
import com.example.fluej.data.dao.MemberDao
import com.example.fluej.data.model.Member
import com.example.fluej.data.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException

class MemberRepository(
    private val memberDao: MemberDao
) {
    suspend fun getMembrosLocais(): List<Member> =
        memberDao.getAllMembers()

    suspend fun adicionarMembro(member: Member) {
        memberDao.insertMember(member)
        enviarParaSupabase(member)
    }

    suspend fun sincronizarPendentes() {
        memberDao.getMembrosNaoSincronizados()
            .forEach { enviarParaSupabase(it) }
    }

    suspend fun baixarDoSupabase() {
        try {
            val remotos = supabaseClient
                .postgrest["members"]
                .select()
                .decodeList<Member>()

            val pendentes = memberDao
                .getMembrosNaoSincronizados()
                .map { it.id }
                .toSet()

            val remotos = supabaseClient
                .postgrest["members"]
                .select{ filter { isIn("id", pendentes.toList()) } }
                .decodeList<Member>()

            memberDao.insertAll(
                remotos
                    .filter { it.id !in pendentes }
                    .map { it.copy(isSynced = true) }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("SupabaseErro", "Falha ao baixar membros: ${e.message}", e)
        }
    }

    suspend fun atualizarSituacao(membro: Member, ativo: Boolean): Boolean {
        val atualizado = membro.copy(ativo = ativo, isSynced = false)
        memberDao.updateMember(atualizado)
        return enviarParaSupabase(atualizado)
    }

    suspend fun definirAtivo(member: Member, ativo: Boolean) {
        atualizarSituacao(member, ativo)
    }

    private suspend fun enviarParaSupabase(member: Member): Boolean {
        return try {
            supabaseClient.postgrest["members"].upsert(member)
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