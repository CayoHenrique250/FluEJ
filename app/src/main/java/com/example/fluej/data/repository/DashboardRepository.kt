package com.example.fluej.data.repository
import com.example.fluej.data.dao.DesempenhoDao
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.api.ApiResultado
import com.example.fluej.data.api.RankingDto
import com.example.fluej.data.model.DesempenhoMensal
import com.example.fluej.data.sampleDataDesempenho

class DashboardRepository(
    private val desempenhoDao: DesempenhoDao,
    private val apiRepository: ApiRepository
) {
    suspend fun desempenhoMensal(): List<DesempenhoMensal> {
        if (desempenhoDao.count() == 0) {
            desempenhoDao.insertAll(sampleDataDesempenho)
        }
        return desempenhoDao.findAll()
    }
    suspend fun ranking(): ApiResultado<RankingDto> {
        return apiRepository.ranking("desc")
    }
}