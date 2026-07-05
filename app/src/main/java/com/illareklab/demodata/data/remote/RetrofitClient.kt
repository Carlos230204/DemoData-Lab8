package com.illareklab.demodata.data.remote

import com.illareklab.demodata.data.session.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient {

    @Volatile
    private var sessionManager: SessionManager? = null

    fun initialize(
        sessionManager: SessionManager
    ) {
        this.sessionManager = sessionManager
    }

    private fun readAccessToken(): String? {
        val manager = sessionManager ?: return null

        return runBlocking {
            manager.accessToken.firstOrNull()
        }
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = AuthInterceptor(
        tokenProvider = ::readAccessToken
    )

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor(authInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(NetworkConstants.BASE_URL)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}