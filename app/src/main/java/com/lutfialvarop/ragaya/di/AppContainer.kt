package com.lutfialvarop.ragaya.di

import android.content.Context
import com.lutfialvarop.ragaya.data.local.TokenManager
import com.lutfialvarop.ragaya.data.remote.RetrofitClient
import com.lutfialvarop.ragaya.data.repository.RagayaRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    private val apiService = RetrofitClient.createApiService(tokenManager)
    val repository = RagayaRepository(apiService, tokenManager)
}