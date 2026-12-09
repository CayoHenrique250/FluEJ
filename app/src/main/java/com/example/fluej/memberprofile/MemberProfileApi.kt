package com.example.fluej.memberprofile

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface MemberProfileApi {
    @GET("v1/membros/{memberId}/perfil")
    suspend fun getProfile(
        @Path("memberId") memberId: String,
    ): MemberProfileResponse

    @GET("v1/membros/{memberId}/documentos")
    suspend fun getDocuments(
        @Path("memberId") memberId: String,
    ): DocumentsResponse

    @GET("v1/membros/{memberId}/desempenho")
    suspend fun getPerformance(
        @Path("memberId") memberId: String,
        @Query("meses") months: Int = 6,
    ): MemberPerformanceResponse

    @POST("v1/membros/{memberId}/documentos/{tipo}/gerar")
    suspend fun generateDocument(
        @Path("memberId") memberId: String,
        @Path("tipo") type: String,
        @Body request: GenerateDocumentRequest,
    ): GeneratedDocumentResponse

    @Multipart
    @POST("v1/membros/{memberId}/documentos/{tipo}/anexar")
    suspend fun uploadSignedDocument(
        @Path("memberId") memberId: String,
        @Path("tipo") type: String,
        @Part file: MultipartBody.Part,
        @Part("data_encerramento") terminationDate: RequestBody?,
    ): Map<String, String>

    @Streaming
    @GET("v1/documentos/{documentId}/download")
    suspend fun downloadDocument(
        @Path("documentId") documentId: String,
    ): ResponseBody

    @GET("v1/documentos/{documentId}/email-draft")
    suspend fun getEmailDraft(
        @Path("documentId") documentId: String,
    ): EmailDraft
}
