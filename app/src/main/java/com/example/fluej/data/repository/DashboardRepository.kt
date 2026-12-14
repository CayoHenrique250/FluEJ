package com.example.fluej.data.repository

import com.example.fluej.data.DesempenhoDao
import com.example.fluej.data.DesempenhoMensal
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.api.ApiResultado
import com.example.fluej.data.api.RankingDto

class DashboardRepository(
    private val desempenhoDao: DesempenhoDao,
    private val apiRepository: ApiRepository,
) {
    suspend fun desempenhoMensal(): List<DesempenhoMensal> = desempenhoDao.findAll()

    suspend fun ranking(): ApiResultado<RankingDto> = apiRepository.ranking("desc")
}
