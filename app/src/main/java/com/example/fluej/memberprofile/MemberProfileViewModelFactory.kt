package com.example.fluej.memberprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.fluej.data.api.ApiConfig
import com.example.fluej.data.supabase
import io.github.jan.supabase.gotrue.auth

class MemberProfileViewModelFactory(
    private val repository: MemberProfileRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MemberProfileViewModel::class.java)) {
            return MemberProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconhecido: ${modelClass.name}")
    }
}

fun createFluEJMemberProfileViewModelFactory(): MemberProfileViewModelFactory {
    val api =
        MemberProfileRetrofitFactory.create(
            baseUrl = ApiConfig.BASE_URL,
            tokenProvider =
                AccessTokenProvider {
                    supabase.auth.currentAccessTokenOrNull()
                },
        )
    return MemberProfileViewModelFactory(MemberProfileRepository(api))
}
