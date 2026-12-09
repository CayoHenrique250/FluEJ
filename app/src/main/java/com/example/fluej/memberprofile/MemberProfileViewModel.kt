package com.example.fluej.memberprofile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File

data class MemberProfileUiState(
    val loading: Boolean = false,
    val loadingMessages: List<String> = listOf("Carregando o perfil do membro…"),
    val profile: MemberProfileResponse? = null,
    val performance: MemberPerformanceResponse? = null,
    val error: String? = null,
    val message: String? = null,
)

data class PreparedMemberEmail(
    val draft: EmailDraft,
    val file: File,
)

class MemberProfileViewModel(private val repository: MemberProfileRepository) : ViewModel() {
    private val _state = MutableStateFlow(MemberProfileUiState())
    val state: StateFlow<MemberProfileUiState> = _state.asStateFlow()

    private val mensagensPerfil =
        listOf(
            "Carregando o perfil do membro…",
            "Buscando os dados pessoais…",
            "Reunindo pontuação e projetos…",
            "Consultando os documentos…",
        )

    private val mensagensDocumento =
        listOf(
            "Preparando o documento…",
            "Processando o arquivo…",
            "Aguardando a resposta do servidor…",
            "Quase lá…",
        )

    private fun readableError(
        error: Throwable,
        fallback: String,
    ): String {
        if (error is HttpException) {
            val body = runCatching { error.response()?.errorBody()?.string() }.getOrNull()
            val detail =
                runCatching {
                    val value = JSONObject(body.orEmpty()).opt("detail")
                    when (value) {
                        null, JSONObject.NULL -> null
                        is String -> value
                        else -> value.toString()
                    }
                }.getOrNull()
            return if (!detail.isNullOrBlank()) {
                "HTTP ${error.code()}: $detail"
            } else {
                "HTTP ${error.code()}: ${error.message()}"
            }
        }
        return error.message ?: fallback
    }

    private suspend fun carregarDados(memberId: String): Pair<MemberProfileResponse, MemberPerformanceResponse> {
        val profile = repository.getProfile(memberId)
        val performance = repository.getPerformance(memberId, 6)
        return profile to performance
    }

    fun load(memberId: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(loading = true, loadingMessages = mensagensPerfil, error = null)
            }
            try {
                val (profile, performance) = carregarDados(memberId)
                _state.update {
                    it.copy(
                        loading = false,
                        profile = profile,
                        performance = performance,
                        error = null,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = readableError(error, "Falha ao carregar perfil."),
                    )
                }
            }
        }
    }

    fun generate(
        memberId: String,
        type: String,
        request: GenerateDocumentRequest,
    ) {
        viewModelScope.launch {
            _state.update {
                it.copy(loading = true, loadingMessages = mensagensDocumento, error = null, message = null)
            }
            try {
                val generated = repository.generate(memberId, type, request)
                val (profile, performance) = carregarDados(memberId)
                _state.update {
                    it.copy(
                        loading = false,
                        profile = profile,
                        performance = performance,
                        message = generated.message,
                        error = null,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = readableError(error, "Não foi possível gerar o termo."),
                    )
                }
            }
        }
    }

    fun upload(
        context: Context,
        memberId: String,
        type: String,
        uri: Uri,
        terminationDate: String?,
    ) {
        viewModelScope.launch {
            _state.update {
                it.copy(loading = true, loadingMessages = mensagensDocumento, error = null, message = null)
            }
            try {
                val response = repository.upload(context, memberId, type, uri, terminationDate)
                val (profile, performance) = carregarDados(memberId)
                _state.update {
                    it.copy(
                        loading = false,
                        profile = profile,
                        performance = performance,
                        message = response["message"] ?: "Documento anexado.",
                        error = null,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = readableError(error, "Não foi possível anexar o documento."),
                    )
                }
            }
        }
    }

    suspend fun download(
        context: Context,
        document: MemberDocument,
    ): File =
        executarComCarregamento(mensagensDocumento) {
            repository.download(context, document.id, document.fileName)
        }

    suspend fun prepararEmail(
        context: Context,
        document: MemberDocument,
    ): PreparedMemberEmail =
        executarComCarregamento(mensagensDocumento) {
            val draft = repository.emailDraft(document.id)
            val file = repository.download(context, document.id, document.fileName)
            PreparedMemberEmail(draft = draft, file = file)
        }

    private suspend fun <T> executarComCarregamento(
        mensagens: List<String>,
        operacao: suspend () -> T,
    ): T {
        _state.update {
            it.copy(loading = true, loadingMessages = mensagens, error = null)
        }
        return try {
            operacao()
        } finally {
            _state.update { it.copy(loading = false) }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(error = null, message = null) }
    }
}
