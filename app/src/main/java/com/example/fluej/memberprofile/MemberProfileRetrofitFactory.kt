package com.example.fluej.memberprofile

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

fun interface AccessTokenProvider {
    fun getAccessToken(): String?
}

class SupabaseBearerInterceptor(
    private val tokenProvider: AccessTokenProvider,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        tokenProvider.getAccessToken()
            ?.takeIf { it.isNotBlank() }
            ?.let { token -> builder.header("Authorization", "Bearer $token") }

        return chain.proceed(builder.build())
    }
}

object MemberProfileRetrofitFactory {
    fun create(
        baseUrl: String,
        tokenProvider: AccessTokenProvider,
    ): MemberProfileApi {
        require(baseUrl.endsWith("/")) {
            "A baseUrl do Retrofit precisa terminar com /"
        }

        val client =
            OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(240, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .callTimeout(300, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor(SupabaseBearerInterceptor(tokenProvider))
                .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MemberProfileApi::class.java)
    }
}
