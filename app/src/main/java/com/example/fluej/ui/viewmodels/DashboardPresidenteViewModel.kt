
package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.repository.DashboardRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardPresidenteViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)

    private val repository =
        DashboardRepository(
            desempenhoDao = database.desempenhoDao(),
            apiRepository = ApiRepository(database.apiCacheDao()),
        )

    private val _uiState = MutableStateFlow(DashboardPresidenteUiState())
    val uiState = _uiState.asStateFlow()

    fun atualizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null) }

            try {
                val registros = repository.desempenhoMensal()

                val resultado = repository.ranking()
                val itens = resultado.dados.itens

                val ativos = PontosTempo.somar(itens.map { it.pontosAtivos })
                val passivos = PontosTempo.somar(itens.map { it.pontosPassivos })
                val total = PontosTempo.somar(listOf(ativos, passivos))

                _uiState.update { estado ->
                    estado.copy(
                        desempenho = registros,
                        totalProjetos = registros.lastOrNull()?.projetosAtivos ?: 0,
                        ranking = itens,
                        totalMembros = itens.size,
                        totalPontosAtivos = ativos,
                        totalPontosPassivos = passivos,
                        totalPontos = total,
                        totalHoras = PontosTempo.horasDecimais(total),
                        usandoCache = resultado.deCache,
                        erro = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ApiErro", "Dashboard presidente: ${e.message}", e)
                _uiState.update {
                    it.copy(erro = "Não foi possível carregar o ranking.")
                }
            } finally {
                _uiState.update { it.copy(carregando = false) }
            }
        }
    }
}
