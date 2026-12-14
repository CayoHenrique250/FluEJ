package com.example.fluej.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.PontosTempo
import com.example.fluej.data.pontos.PontosPassivosCargo
import com.example.fluej.data.pontos.PontosPassivosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PontosPassivosViewModel : ViewModel() {
    private val repository = PontosPassivosRepository()

    var cargos by mutableStateOf<List<PontosPassivosCargo>>(emptyList())
        private set

    val valoresEditados = mutableStateMapOf<String, String>()

    var carregando by mutableStateOf(false)
        private set
    var salvando by mutableStateOf(false)
        private set
    var creditando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    fun carregar() {
        if (carregando) return
        viewModelScope.launch {
            carregando = true
            erro = null
            try {
                cargos = repository.buscarCargos()
                valoresEditados.clear()
                cargos.forEach { cargo ->
                    valoresEditados[cargo.cargo] = PontosTempo.formatar(cargo.pontosSemanais)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível carregar os cargos."
            } finally {
                carregando = false
            }
        }
    }

    fun alterarValor(
        cargo: String,
        valor: String,
    ) {
        if (PontosTempo.entradaPodeSerDigitada(valor)) {
            valoresEditados[cargo] = valor
            erro = null
            mensagem = null
        }
    }

    fun salvar() {
        if (salvando) return

        val atualizados =
            cargos.map { cargo ->
                val entrada = valoresEditados[cargo.cargo].orEmpty()
                val pontos =
                    PontosTempo.parseEntrada(entrada)
                        ?: run {
                            erro = "Valor inválido para ${cargo.cargo}. Use H.MM e minutos entre 00 e 59."
                            return
                        }
                cargo.copy(pontosSemanais = pontos)
            }

        viewModelScope.launch {
            salvando = true
            erro = null
            mensagem = null
            try {
                repository.salvarTodos(atualizados)
                cargos = atualizados
                valoresEditados.clear()
                cargos.forEach { valoresEditados[it.cargo] = PontosTempo.formatar(it.pontosSemanais) }
                mensagem = "Pontuações passivas atualizadas."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível salvar as pontuações."
            } finally {
                salvando = false
            }
        }
    }

    fun creditarSemana() {
        if (creditando) return
        viewModelScope.launch {
            creditando = true
            erro = null
            mensagem = null
            try {
                val quantidade = repository.creditarPontosSemanais()
                mensagem = "$quantidade lançamentos passivos processados nesta semana."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível lançar os pontos passivos."
            } finally {
                creditando = false
            }
        }
    }

    fun limparMensagens() {
        erro = null
        mensagem = null
    }
}
