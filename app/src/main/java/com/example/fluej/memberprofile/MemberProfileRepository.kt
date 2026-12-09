package com.example.fluej.memberprofile

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class MemberProfileRepository(private val api: MemberProfileApi) {
    suspend fun getProfile(memberId: String) = api.getProfile(memberId)

    suspend fun getDocuments(memberId: String) = api.getDocuments(memberId)

    suspend fun getPerformance(
        memberId: String,
        months: Int = 6,
    ) = api.getPerformance(memberId, months)

    suspend fun generate(
        memberId: String,
        type: String,
        request: GenerateDocumentRequest,
    ) = api.generateDocument(memberId, type, request)

    suspend fun emailDraft(documentId: String) = api.getEmailDraft(documentId)

    suspend fun download(
        context: Context,
        documentId: String,
        filename: String,
    ): File {
        val body = api.downloadDocument(documentId)
        val safeName = filename.substringAfterLast('/').substringAfterLast('\\')
        val output = File(context.cacheDir, safeName)
        body.byteStream().use { input -> output.outputStream().use { outputStream -> input.copyTo(outputStream) } }
        return output
    }

    suspend fun upload(
        context: Context,
        memberId: String,
        type: String,
        uri: Uri,
        terminationDate: String?,
    ): Map<String, String> {
        val input =
            context.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Não foi possível abrir o PDF selecionado.")
        val temp = File.createTempFile("fluej_document_", ".pdf", context.cacheDir)
        input.use { source -> temp.outputStream().use { destination -> source.copyTo(destination) } }
        try {
            val requestBody = temp.asRequestBody("application/pdf".toMediaType())
            val part = MultipartBody.Part.createFormData("file", temp.name, requestBody)
            val datePart = terminationDate?.toRequestBody("text/plain".toMediaType())
            return api.uploadSignedDocument(memberId, type, part, datePart)
        } finally {
            temp.delete()
        }
    }
}
