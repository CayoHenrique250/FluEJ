package com.example.fluej.ui.viewmodels

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluej.data.AppDatabase
import com.example.fluej.data.Member
import com.example.fluej.data.MemberPrivateDataPayload
import com.example.fluej.data.MemberPrivateDataRepository
import com.example.fluej.data.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterMemberViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).memberDao()
    private val repository = MemberRepository(dao)
    private val privateDataRepository = MemberPrivateDataRepository()

    private var membroPendente: Member? = null
    private var membroPaiSalvoNoServidor = false

    var nome by mutableStateOf("")
    var cpf by mutableStateOf("")
    var dataNascimento by mutableStateOf("")
    var email by mutableStateOf("")
    var telefone by mutableStateOf("")

    var rg by mutableStateOf("")
    var nacionalidade by mutableStateOf("")
    var estadoCivil by mutableStateOf("")
    var profissao by mutableStateOf("")
    var endereco by mutableStateOf("")
    var dataInicioVoluntariado by mutableStateOf("")

    var cargo by mutableStateOf("")
    var setor by mutableStateOf("")

    var erro by mutableStateOf<String?>(null)
        private set
    var carregandoInicial by mutableStateOf(false)
        private set
    var salvando by mutableStateOf(false)
        private set

    init {

        viewModelScope.launch {
            carregandoInicial = true
            try {
                withContext(Dispatchers.IO) {
                    repository.sincronizarPendentes()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível sincronizar os cadastros pendentes."
            } finally {
                carregandoInicial = false
            }
        }
    }

    private fun validar(): String? {
        if (nome.isBlank()) return "Informe o nome completo."
        if (cpf.filter(Char::isDigit).length != 11) return "Informe um CPF com 11 dígitos."
        if (dataNascimento.isBlank()) return "Informe a data de nascimento."
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Informe um e-mail válido."
        }
        if (telefone.filter(Char::isDigit).length !in 10..11) return "Informe um telefone válido."
        if (rg.isBlank()) return "Informe o RG."
        if (nacionalidade.isBlank()) return "Informe a nacionalidade."
        if (estadoCivil.isBlank()) return "Selecione o estado civil."
        if (profissao.isBlank()) return "Informe a profissão."
        if (endereco.isBlank()) return "Informe o endereço completo."
        if (dataInicioVoluntariado.isBlank()) return "Informe a data de início do voluntariado."
        if (cargo.isBlank()) return "Selecione o cargo."
        if (setor.isBlank()) return "Selecione o setor."
        return null
    }

    fun saveMember(onSuccess: () -> Unit) {
        erro = validar()
        if (erro != null || salvando) return

        viewModelScope.launch {
            salvando = true
            erro = null

            try {
                val membro =
                    membroPendente ?: Member(
                        nome = nome.trim(),
                        cpf = cpf.filter(Char::isDigit).let(::formatarCpf),
                        dataNascimento = dataNascimento.trim(),
                        email = email.trim(),
                        telefone = telefone.filter(Char::isDigit).let(::formatarTelefone),
                        cargo = cargo.trim(),
                        setor = setor.trim(),
                    ).also { membroPendente = it }

                if (!membroPaiSalvoNoServidor) {
                    withContext(Dispatchers.IO) {
                        repository.adicionarMembro(membro)
                    }
                    membroPaiSalvoNoServidor = true
                }

                val dadosPrivados =
                    MemberPrivateDataPayload(
                        memberId = membro.id,
                        nome = nome.trim(),
                        email = email.trim(),
                        telefone = telefone.filter(Char::isDigit).let(::formatarTelefone),
                        dataNascimento = dataParaIso(dataNascimento),
                        cpf = cpf.filter(Char::isDigit).let(::formatarCpf),
                        rg = rg.trim(),
                        nacionalidade = nacionalidade.trim(),
                        estadoCivil = estadoCivil.trim(),
                        profissao = profissao.trim(),
                        endereco = endereco.trim(),
                        dataInicioVoluntariado = dataParaIso(dataInicioVoluntariado),
                    )

                withContext(Dispatchers.IO) {
                    privateDataRepository.salvar(dadosPrivados)
                }

                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível concluir o cadastro."
            } finally {
                salvando = false
            }
        }
    }

    private fun dataParaIso(data: String): String {
        val partes = data.split("/")
        require(partes.size == 3) { "Data inválida. Selecione novamente no calendário." }
        val dia = partes[0].padStart(2, '0')
        val mes = partes[1].padStart(2, '0')
        val ano = partes[2]
        require(ano.length == 4) { "Ano inválido. Selecione novamente no calendário." }
        return "$ano-$mes-$dia"
    }

    private fun formatarCpf(digits: String): String =
        buildString {
            digits.forEachIndexed { index, char ->
                append(char)
                if (index == 2 || index == 5) append('.')
                if (index == 8) append('-')
            }
        }

    private fun formatarTelefone(digits: String): String =
        buildString {
            digits.forEachIndexed { index, char ->
                if (index == 0) append('(')
                append(char)
                if (index == 1) append(") ")
                if (index == 6) append('-')
            }
        }
}
