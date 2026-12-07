package com.example.fluej.ui.membro

import com.example.fluej.data.model.Activity

data class PointsHistoryItem(
    val id: String,
    val date: String,
    val points: Int,
    val hours: Double,
    val project: String?
) {
    companion object {
        fun fromActivity(
            activity: Activity,
            projectNames: Map<String, String>
        ) = PointsHistoryItem(
            id = activity.id,
            date = activity.data,
            points = activity.pontos,
            hours = activity.horas,
            project = activity.projectId?.let(projectNames::get)
        )
    }
}
