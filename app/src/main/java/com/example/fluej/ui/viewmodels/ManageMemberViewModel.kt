package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.repository.ActivityRepository
import com.example.fluej.data.repository.MemberRepository
import com.example.fluej.data.repository.ProjectRepository
import com.example.fluej.ui.membro.PointsHistoryItem
import com.example.fluej.ui.membro.ScoreDashboardItem
import com.example.fluej.ui.membros.MemberLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class ManageMemberViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val memberRepository = MemberRepository(db.memberDao())
    private val activityRepository = ActivityRepository(db.activityDao())
    private val projectRepository = ProjectRepository(db)

    var member by mutableStateOf<MemberLong?>(null)
        private set

    val active: Boolean by derivedStateOf { member?.active ?: false }

    var pointsHistoryItems by mutableStateOf<List<PointsHistoryItem>>(listOf())
        private set

    val scoreDashboardItems: List<ScoreDashboardItem> by derivedStateOf {
        buildScoreDashboardItems(pointsHistoryItems)
    }

    var loading by mutableStateOf(false)
        private set

    fun update(memberId: String) {
        viewModelScope.launch {
            loading = true
            try {
                load(memberId)
                memberRepository.sincronizarPendentes()
                activityRepository.sincronizarPendentes()
                memberRepository.baixarDoSupabase()
                activityRepository.baixarDoSupabase()
                load(memberId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "ManageMemberScreen",
                    "Falha ao atualizar dados do membro ${member?.name}: ${e.message}",
                    e
                )
            } finally {
                loading = false
            }
        }
    }

    private suspend fun load(memberId: String) {
        member = memberRepository.getLocalMember(memberId)
            ?.let (MemberLong::fromMember)
            ?: member

        val memberPoints = activityRepository
            .getMemberPointsByPeriod(
                memberId,
                "0000-01-01",
                "9999-12-31"
            )

        val projectIds = memberPoints.mapNotNull { it.projectId }.distinct()
        val projectNames = if (projectIds.isEmpty()) {
            emptyMap()
        } else {
            projectRepository.getProjectNamesByIds(projectIds).associate { it.id to it.nome }
        }

        pointsHistoryItems = memberPoints.map {
            activity -> PointsHistoryItem.fromActivity(activity, projectNames)
        }
    }

    private fun buildScoreDashboardItems(history: List<PointsHistoryItem>): List<ScoreDashboardItem> {
        val total = history.sumOf { it.points }
        val active = history.filter { it.project != null }.sumOf { it.points }
        val hours = history.sumOf { it.hours }

        return listOf(
            ScoreDashboardItem(label = "Pontos ativos", value = active.toString()),
            ScoreDashboardItem(label = "Pontos passivos", value = (total - active).toString()),
            ScoreDashboardItem(label = "Total de pontos", value = total.toString()),
            ScoreDashboardItem(label = "Horas acumuladas", value = "${
                String.format(Locale.getDefault(), "%.2f", hours)
            }h"),
        )
    }
}