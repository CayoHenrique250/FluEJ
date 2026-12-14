package com.example.fluej.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class Periodo(val rotulo: String) {
    SEMANAL("Semanal"),
    MENSAL("Mensal"),
    ANUAL("Anual"),
}

object ReportDates {
    private fun localIso() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun utcIso() =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun intervalo(periodo: Periodo): Pair<String, String> {
        val fmt = localIso()
        val cal = Calendar.getInstance()
        return when (periodo) {
            Periodo.SEMANAL -> {
                val diasDesdeSegunda = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                cal.add(Calendar.DAY_OF_YEAR, -diasDesdeSegunda)
                val inicio = fmt.format(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, 6)
                inicio to fmt.format(cal.time)
            }

            Periodo.MENSAL -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val inicio = fmt.format(cal.time)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                inicio to fmt.format(cal.time)
            }

            Periodo.ANUAL -> {
                val ano = cal.get(Calendar.YEAR)
                "$ano-01-01" to "$ano-12-31"
            }
        }
    }

    fun isoDeMillisUtc(millis: Long): String = utcIso().format(Date(millis))

    fun millisUtcDeIso(iso: String): Long? =
        try {
            utcIso().parse(iso)?.time
        } catch (e: Exception) {
            null
        }

    fun br(iso: String): String {
        val p = iso.split("-")
        return if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else iso
    }
}

fun formatarHoras(horas: Double): String {
    val minutosTotais = (horas * 60).toInt()
    val h = minutosTotais / 60
    val m = minutosTotais % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

data class LinhaRelatorio(
    val nome: String,
    val cargo: String,
    val setor: String,
    val pontosAtivosPorMes: List<Float>,
    val pontosPassivosPorMes: List<Float>,
    val totalPontosAtivos: Float,
    val totalPontosPassivos: Float,
) {
    val totalPontos: Float
        get() = PontosTempo.somar(listOf(totalPontosAtivos, totalPontosPassivos))

    val totalHoras: Double
        get() = PontosTempo.horasDecimais(totalPontos)
}

data class Relatorio(
    val inicio: String,
    val fim: String,
    val meses: List<String>,
    val linhas: List<LinhaRelatorio>,
) {
    val totalPontosAtivos: Float
        get() = PontosTempo.somar(linhas.map { it.totalPontosAtivos })

    val totalPontosPassivos: Float
        get() = PontosTempo.somar(linhas.map { it.totalPontosPassivos })

    val totalPontos: Float
        get() = PontosTempo.somar(listOf(totalPontosAtivos, totalPontosPassivos))

    val totalHoras: Double
        get() = PontosTempo.horasDecimais(totalPontos)

    private val mostrarMeses: Boolean get() = meses.size > 1

    private fun totaisAtivosPorMes(): List<Float> = meses.indices.map { i -> PontosTempo.somar(linhas.map { it.pontosAtivosPorMes[i] }) }

    private fun totaisPassivosPorMes(): List<Float> =
        meses.indices.map { i -> PontosTempo.somar(linhas.map { it.pontosPassivosPorMes[i] }) }

    val cabecalho: List<String>
        get() =
            buildList {
                add("Nome")
                add("Cargo")
                add("Setor")
                if (mostrarMeses) {
                    meses.forEach { add("Ativos $it") }
                    meses.forEach { add("Passivos $it") }
                }
                add("Pontos ativos")
                add("Pontos passivos")
                add("Total H.MM")
                add("Total de horas")
            }

    fun linhasTexto(): List<List<String>> =
        linhas.map { linha ->
            buildList {
                add(linha.nome)
                add(linha.cargo)
                add(linha.setor)
                if (mostrarMeses) {
                    linha.pontosAtivosPorMes.forEach { add(PontosTempo.formatar(it)) }
                    linha.pontosPassivosPorMes.forEach { add(PontosTempo.formatar(it)) }
                }
                add(PontosTempo.formatar(linha.totalPontosAtivos))
                add(PontosTempo.formatar(linha.totalPontosPassivos))
                add(PontosTempo.formatar(linha.totalPontos))
                add(formatarHoras(linha.totalHoras))
            }
        }

    fun totalTexto(): List<String> =
        buildList {
            add("Total")
            add("")
            add("")
            if (mostrarMeses) {
                totaisAtivosPorMes().forEach { add(PontosTempo.formatar(it)) }
                totaisPassivosPorMes().forEach { add(PontosTempo.formatar(it)) }
            }
            add(PontosTempo.formatar(totalPontosAtivos))
            add(PontosTempo.formatar(totalPontosPassivos))
            add(PontosTempo.formatar(totalPontos))
            add(formatarHoras(totalHoras))
        }

    fun tabelaExcel(): List<List<Any>> {
        val corpo =
            linhas.map { linha ->
                buildList<Any> {
                    add(linha.nome)
                    add(linha.cargo)
                    add(linha.setor)
                    if (mostrarMeses) {
                        addAll(linha.pontosAtivosPorMes.map(PontosTempo::formatar))
                        addAll(linha.pontosPassivosPorMes.map(PontosTempo::formatar))
                    }
                    add(PontosTempo.formatar(linha.totalPontosAtivos))
                    add(PontosTempo.formatar(linha.totalPontosPassivos))
                    add(PontosTempo.formatar(linha.totalPontos))
                    add(linha.totalHoras)
                }
            }

        val total = totalTexto().map { it as Any }
        return listOf<List<Any>>(cabecalho) + corpo + listOf(total)
    }
}

object RelatorioBuilder {
    private val nomesMeses =
        listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")

    private fun mesesDoIntervalo(
        inicio: String,
        fim: String,
    ): List<String> {
        var ano = inicio.substring(0, 4).toInt()
        var mes = inicio.substring(5, 7).toInt()
        val anoFim = fim.substring(0, 4).toInt()
        val mesFim = fim.substring(5, 7).toInt()
        val lista = mutableListOf<String>()
        while (ano < anoFim || (ano == anoFim && mes <= mesFim)) {
            lista += String.format(Locale.US, "%04d-%02d", ano, mes)
            mes++
            if (mes > 12) {
                mes = 1
                ano++
            }
        }
        return lista
    }

    private fun rotulo(anoMes: String): String = "${nomesMeses[anoMes.substring(5, 7).toInt() - 1]}/${anoMes.substring(0, 4)}"

    fun construir(
        inicio: String,
        fim: String,
        membros: List<Member>,
        atividades: List<Activity>,
    ): Relatorio {
        val chaves = mesesDoIntervalo(inicio, fim)
        val porMembro = atividades.groupBy { it.memberId }

        val linhas =
            membros.sortedBy { it.nome.lowercase() }.map { membro ->
                val registros = porMembro[membro.id].orEmpty()
                val ativos = registros.filter { it.tipoPontuacao == Activity.TIPO_ATIVO }
                val passivos = registros.filter { it.tipoPontuacao == Activity.TIPO_PASSIVO }

                LinhaRelatorio(
                    nome = membro.nome,
                    cargo = membro.cargo,
                    setor = membro.setor,
                    pontosAtivosPorMes =
                        chaves.map { chave ->
                            PontosTempo.somar(ativos.filter { it.data.startsWith(chave) }.map { it.pontos })
                        },
                    pontosPassivosPorMes =
                        chaves.map { chave ->
                            PontosTempo.somar(passivos.filter { it.data.startsWith(chave) }.map { it.pontos })
                        },
                    totalPontosAtivos = PontosTempo.somar(ativos.map { it.pontos }),
                    totalPontosPassivos = PontosTempo.somar(passivos.map { it.pontos }),
                )
            }

        return Relatorio(inicio, fim, chaves.map(::rotulo), linhas)
    }
}
