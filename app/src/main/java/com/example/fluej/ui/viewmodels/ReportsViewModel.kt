package com.example.fluej.ui.viewmodels

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fluej.data.ActivityRepository
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.Member
import com.example.fluej.data.MemberRepository
import com.example.fluej.data.Periodo
import com.example.fluej.data.Relatorio
import com.example.fluej.data.RelatorioBuilder
import com.example.fluej.data.ReportDates
import com.example.fluej.data.XlsxWriter
import com.example.fluej.data.api.ApiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun activityReportsViewModel(): ReportsViewModel {
    var context: Context = LocalContext.current
    while (context is ContextWrapper && context !is ComponentActivity) {
        context = context.baseContext
    }
    return viewModel(viewModelStoreOwner = context as ComponentActivity)
}

class ReportsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val memberRepository = MemberRepository(db.memberDao())
    private val atividadeRepository = ActivityRepository(db.activityDao())
    private val apiRepository = ApiRepository(db.apiCacheDao())

    var periodo by mutableStateOf(Periodo.SEMANAL)
        private set
    var inicio by mutableStateOf("")
        private set
    var fim by mutableStateOf("")
        private set

    var cargo by mutableStateOf<String?>(null)
        private set

    var membroId by mutableStateOf<String?>(null)
        private set

    var todosMembros by mutableStateOf<List<Member>>(emptyList())
        private set
    var relatorio by mutableStateOf<Relatorio?>(null)
        private set
    var carregando by mutableStateOf(false)
        private set
    var recalculando by mutableStateOf(false)
        private set
    var exportando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    val membrosFiltrados: List<Member>
        get() =
            todosMembros
                .filter { cargo == null || it.cargo == cargo }
                .sortedBy { it.nome.lowercase() }

    private var jobRecalculo: Job? = null

    private data class SegmentoMes(
        val chaveMes: String,
        val inicio: String,
        val fim: String,
    )

    init {
        val (i, f) = ReportDates.intervalo(Periodo.SEMANAL)
        inicio = i
        fim = f
    }

    fun atualizar() {
        viewModelScope.launch {
            carregando = true
            try {
                carregarLocal()
                sincronizar()
                carregarLocal()
            } finally {
                carregando = false
            }
        }
    }

    private suspend fun sincronizar() {
        memberRepository.sincronizarPendentes()
        atividadeRepository.sincronizarPendentes()
        memberRepository.baixarDoSupabase()
        atividadeRepository.baixarDoSupabase()
    }

    private suspend fun carregarLocal() {
        todosMembros = memberRepository.getMembrosLocais()
        if (membroId != null && todosMembros.none { it.id == membroId }) membroId = null
        recalcular()
    }

    private fun segmentosDoIntervalo(dataInicio: String, dataFim: String): List<SegmentoMes> {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val primeiraData = formato.parse(dataInicio)
            ?: throw IllegalArgumentException("Data inicial inválida: $dataInicio")
        val ultimaData = formato.parse(dataFim)
            ?: throw IllegalArgumentException("Data final inválida: $dataFim")

        val cursor = Calendar.getInstance().apply {
            time = primeiraData
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val limite = Calendar.getInstance().apply {
            time = ultimaData
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        require(!cursor.after(limite)) { "A data final não pode ser anterior à inicial." }

        val formatoMes = SimpleDateFormat("yyyy-MM", Locale.US)
        val segmentos = mutableListOf<SegmentoMes>()

        while (!cursor.after(limite)) {
            val fimDoMes = (cursor.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            }
            if (fimDoMes.after(limite)) fimDoMes.time = limite.time

            segmentos += SegmentoMes(
                chaveMes = formatoMes.format(cursor.time),
                inicio = formato.format(cursor.time),
                fim = formato.format(fimDoMes.time),
            )

            cursor.time = fimDoMes.time
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }

        return segmentos
    }

    private suspend fun buscarPontosPassivosPorMes(
        segmentos: List<SegmentoMes>,
    ): Map<String, Map<String, Float>> {
        val resultado = mutableMapOf<String, MutableMap<String, Float>>()

        segmentos.forEach { segmento ->
            val ranking = apiRepository
                .rankingPeriodo(segmento.inicio, segmento.fim, ordem = "desc")
                .dados

            ranking.itens.forEach { item ->
                resultado.getOrPut(item.membroId) { mutableMapOf() }[segmento.chaveMes] =
                    item.pontosPassivos
            }
        }

        return resultado
    }

    private suspend fun recalcular() {
        val membros =
            todosMembros.filter {
                (cargo == null || it.cargo == cargo) && (membroId == null || it.id == membroId)
            }
        val atividades = atividadeRepository.getPorPeriodo(inicio, fim)
        val segmentos = segmentosDoIntervalo(inicio, fim)

        val passivosPorMembro =
            try {
                buscarPontosPassivosPorMes(segmentos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Relatorio", "Falha ao consultar pontos passivos da API: ${e.message}", e)
                mensagem = "Não foi possível atualizar os pontos passivos pela API. Confira sua conexão e tente novamente."
                emptyMap()
            }

        relatorio = RelatorioBuilder.construir(
            inicio = inicio,
            fim = fim,
            membros = membros,
            atividades = atividades,
            passivosPorMembroPorMes = passivosPorMembro,
        )
    }

    private fun recalcularAsync() {
        jobRecalculo?.cancel()
        jobRecalculo =
            viewModelScope.launch {
                recalculando = true
                try {
                    recalcular()
                } finally {
                    recalculando = false
                }
            }
    }

    fun selecionarPeriodo(novo: Periodo) {
        periodo = novo
        val (i, f) = ReportDates.intervalo(novo)
        inicio = i
        fim = f
        recalcularAsync()
    }

    fun definirIntervalo(
        novoInicio: String,
        novoFim: String,
    ) {
        inicio = novoInicio
        fim = novoFim
        recalcularAsync()
    }

    fun selecionarCargo(novo: String?) {
        cargo = novo
        val membroAindaValido =
            todosMembros.any {
                it.id == membroId && (novo == null || it.cargo == novo)
            }
        if (!membroAindaValido) membroId = null
        recalcularAsync()
    }

    fun selecionarMembro(id: String?) {
        membroId = id
        recalcularAsync()
    }

    fun nomeArquivo(): String = "relatorio_${inicio}_a_$fim.xlsx"

    fun exportar(uri: Uri) {
        val rel = relatorio ?: return
        if (exportando) return
        viewModelScope.launch {
            exportando = true
            try {
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)
                        ?.use { XlsxWriter.escrever(rel.tabelaExcel(), it) }
                        ?: throw IOException("Não foi possível abrir o arquivo")
                }
                mensagem = "Relatório salvo com sucesso!"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Relatorio", "Falha ao exportar: ${e.message}", e)
                mensagem = "Erro ao salvar o relatório: ${e.message}"
            } finally {
                exportando = false
            }
        }
    }

    fun limparMensagem() {
        mensagem = null
    }
}
