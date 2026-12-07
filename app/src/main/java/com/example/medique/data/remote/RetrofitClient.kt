package com.example.medique.data.remote

import android.content.Context
import com.example.medique.data.local.TokenStorage
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 10.0.2.2 mengarah ke localhost komputer dari Android Emulator
    private const val BASE_URL = "http://10.0.2.2:3000/"

    @Volatile
    private var apiServiceInstance: MediQueueApiService? = null

    fun getApiService(context: Context): MediQueueApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: buildApiService(context.applicationContext).also {
                apiServiceInstance = it
            }
        }
    }

    private fun buildApiService(appContext: Context): MediQueueApiService {
        val tokenStorage = TokenStorage(appContext)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
            // Jangan mencetak token pada log sesuai ketentuan keamanan SRS
            redactHeader("Authorization")
        }

        // Client khusus refresh token (tanpa Authenticator agar tidak terjadi loop)
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        val refreshApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MediQueueApiService::class.java)

        val mainClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenStorage))
            .authenticator(TokenAuthenticator(tokenStorage, refreshApiService))
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(mainClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MediQueueApiService::class.java)
    }
}