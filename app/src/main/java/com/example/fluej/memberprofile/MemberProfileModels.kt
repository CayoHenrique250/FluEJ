package com.example.fluej.memberprofile

import com.google.gson.annotations.SerializedName

data class MemberProfileResponse(
    @SerializedName("membro") val membro: MemberSummary,
    @SerializedName("dados_pessoais") val dadosPessoais: MemberPrivateData,
    @SerializedName("documentos") val documentos: List<MemberDocument>,
    val permissoes: MemberProfilePermissions = MemberProfilePermissions(),
)

data class MemberProfilePermissions(
    @SerializedName("gerenciar_documentos") val gerenciarDocumentos: Boolean = false,
    @SerializedName("baixar_documentos") val baixarDocumentos: Boolean = false,
)

data class MemberSummary(
    val id: String,
    val nome: String?,
    val cargo: String?,
    val setor: String?,
    val ativo: Boolean,
    val email: String? = null,
    val telefone: String? = null,
)

data class MemberPrivateData(
    @SerializedName("member_id") val memberId: String? = null,
    val nome: String? = null,
    val email: String? = null,
    @SerializedName("telefone") val telefone: String? = null,
    @SerializedName("data_nascimento") val dataNascimento: String? = null,
    val cpf: String? = null,
    val rg: String? = null,
    val nacionalidade: String? = null,
    @SerializedName("estado_civil") val estadoCivil: String? = null,
    val profissao: String? = null,
    val endereco: String? = null,
    @SerializedName("data_inicio_voluntariado") val dataInicioVoluntariado: String? = null,
)

data class MemberDocument(
    val id: String,
    @SerializedName("member_id") val memberId: String,
    val tipo: String,
    val status: String,
    @SerializedName("file_name") val fileName: String,
    @SerializedName("mime_type") val mimeType: String? = null,
    val version: Int,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("uploaded_at") val uploadedAt: String? = null,
    @SerializedName("data_encerramento") val dataEncerramento: String? = null,
)

data class GenerateDocumentRequest(
    @SerializedName("data_assinatura") val dataAssinatura: String? = null,
    @SerializedName("data_termino_prevista") val dataTerminoPrevista: String? = null,
    @SerializedName("data_inicio_voluntariado") val dataInicioVoluntariado: String? = null,
    @SerializedName("data_fim_atividades") val dataFimAtividades: String? = null,
    @SerializedName("data_encerramento") val dataEncerramento: String? = null,
)

data class GeneratedDocumentResponse(
    val id: String,
    @SerializedName("member_id") val memberId: String,
    val tipo: String,
    val status: String,
    @SerializedName("file_name") val fileName: String,
    val message: String,
)

data class DocumentsResponse(
    val total: Int,
    val itens: List<MemberDocument>,
)

data class EmailDraft(
    val to: String,
    val subject: String,
    val body: String,
    @SerializedName("file_name") val fileName: String,
    @SerializedName("document_id") val documentId: String,
    @SerializedName("prepared_at") val preparedAt: String,
)

data class MemberPerformanceResponse(
    val membro: MemberSummary? = null,
    @SerializedName("total_pontos") val totalPontos: Float = 0f,
    @SerializedName("total_horas") val totalHoras: Double = 0.0,
    @SerializedName("pontos_ativos") val pontosAtivos: Float = 0f,
    @SerializedName("pontos_passivos") val pontosPassivos: Float = 0f,
    @SerializedName("pontos_por_mes") val pontosPorMes: List<MonthlyPoints> = emptyList(),
    val projetos: List<MemberProject> = emptyList(),
)

data class MonthlyPoints(
    val mes: String,
    val pontos: Float,
    @SerializedName("pontos_ativos") val pontosAtivos: Float = 0f,
    @SerializedName("pontos_passivos") val pontosPassivos: Float = 0f,
    val horas: Double,
)

data class MemberProject(
    val id: String,
    val nome: String,
    @SerializedName("total_pontos") val totalPontos: Int? = null,
)
