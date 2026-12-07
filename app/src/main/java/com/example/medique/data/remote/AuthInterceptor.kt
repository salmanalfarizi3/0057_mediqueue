package com.example.medique.data.remote

import com.example.medique.data.local.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Endpoint publik tidak perlu menyertakan Bearer Token
        val isPublicAuthEndpoint = path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register") ||
                path.endsWith("/api/auth/refresh")

        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking { tokenStorage.getAccessToken() }
        if (accessToken.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}