package com.example.medique.data.remote

import com.example.medique.data.local.TokenStorage
import com.example.medique.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refreshApiService: MediQueueApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Cegah infinite loop jika retry sudah lebih dari 1 kali
        if (responseCount(response) >= 2) {
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/api/auth/login") ||
            path.endsWith("/api/auth/register") ||
            path.endsWith("/api/auth/refresh")
        ) {
            return null
        }

        synchronized(this) {
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            val currentAccessToken = runBlocking { tokenStorage.getAccessToken() }

            // Jika token sudah diperbarui oleh request lain yang berjalan bersamaan, pakai token baru
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenStorage.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenStorage.clearSession() }
                return null
            }

            return try {
                val refreshResponse = runBlocking {
                    refreshApiService.refreshToken(RefreshTokenRequest(refreshToken))
                }

                val newTokens = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && newTokens != null) {
                    val currentRole = runBlocking {
                        var role = "PASIEN"
                        tokenStorage.userRoleFlow.collect { savedRole ->
                            if (!savedRole.isNullOrBlank()) role = savedRole
                            return@collect
                        }
                        role
                    }
                    runBlocking {
                        tokenStorage.saveSession(
                            accessToken = newTokens.accessToken,
                            refreshToken = newTokens.refreshToken,
                            role = currentRole
                        )
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                } else {
                    runBlocking { tokenStorage.clearSession() }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}