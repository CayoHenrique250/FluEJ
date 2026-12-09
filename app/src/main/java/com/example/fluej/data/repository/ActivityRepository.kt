package com.example.fluej.data.repository

import android.util.Log
import com.example.fluej.data.dao.ActivityDao
import com.example.fluej.data.model.Activity
import com.example.fluej.data.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException

class ActivityRepository(private val dao: ActivityDao) {

    suspend fun getPorPeriodo(
        inicio: String,
        fim: String
    ): List<Activity> {
        return dao.getPorPeriodo(inicio, fim)
    }

    suspend fun getMemberPointsByPeriod(
        memberId: String,
        start: String,
        end: String
    ): List<Activity> {
        return dao.getMemberPointsByPeriod(memberId, start, end)
    }

    suspend fun adicionarAtividade(atividade: Activity): Boolean {
        dao.insertActivity(atividade)
        return enviar(atividade)
    }

    suspend fun sincronizarPendentes() {
        dao.getNaoSincronizadas().forEach { atividade ->
            enviar(atividade)
        }
    }

    suspend fun baixarDoSupabase() {
        try {
            val pendentes = dao.getNaoSincronizadas()
                .map { it.id }
                .toSet()

            val remotas = supabaseClient
                .postgrest["atividades"]
                .select { filter { isIn ("id", pendentes.toList()) } }
                .decodeList<Activity>()

            dao.insertAll(
                remotas
                    .filter { it.id !in pendentes }
                    .map { it.copy(isSynced = true) }
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "SupabaseErro",
                "Falha ao baixar atividades: ${e.message}",
                e
            )
        }
    }

    private suspend fun enviar(atividade: Activity): Boolean {
        return try {
            supabaseClient
                .postgrest["atividades"]
                .upsert(atividade)

            dao.updateActivity(
                atividade.copy(isSynced = true)
            )

            true

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "SupabaseErro",
                "Falha ao enviar atividade: ${e.message}",
                e
            )

            false
        }
    }
}