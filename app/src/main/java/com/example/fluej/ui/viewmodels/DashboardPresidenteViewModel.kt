package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.model.DesempenhoMensal
import com.example.fluej.data.api.ApiRepository
import com.example.fluej.data.api.RankingItemDto
import com.example.fluej.data.sampleDataDesempenho
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.fluej.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DashboardPresidenteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DashboardRepository(
        desempenhoDao = AppDatabase.getDatabase(application).desempenhoDao(),
        apiRepository = ApiRepository(AppDatabase.getDatabase(application).apiCacheDao())
    )
    private val _uiState = MutableStateFlow(DashboardPresidenteUiState())
    val uiState = _uiState.asStateFlow()

    fun atualizar() {
        viewModelScope.launch {
            _uiState.update { estado -> estado.copy(carregando = true) }
            try {
                val registros = repository.desempenhoMensal()
                _uiState.update { estado ->
                    estado.copy(
                        desempenho = registros,
                        totalProjetos = registros.lastOrNull()?.projetosAtivos ?: 0
                    )
                }

                val resultado = repository.ranking()
                val itens = resultado.dados.itens
                _uiState.update { estado ->
                    estado.copy(
                        ranking = itens,
                        totalMembros = itens.size,
                        totalPontos = itens.sumOf { it.pontos },
                        totalHoras = itens.sumOf { it.horas },
                        usandoCache = resultado.deCache,
                        erro = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ApiErro", "Dashboard presidente: ${e.message}", e)
                _uiState.update { estado ->
                    estado.copy(erro = "Não foi possível carregar o ranking.")
                }
            } finally {
                _uiState.update { estado -> estado.copy(carregando = false) }
            }
        }
    }
}