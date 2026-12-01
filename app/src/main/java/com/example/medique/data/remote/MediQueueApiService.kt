package com.example.medique.data.remote


import com.example.medique.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface MediQueueApiService {
    

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthResponse>>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<TokenPairResponse>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("api/users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    // ================= MANAJEMEN LAYANAN POLI (REQ-6 s.d. REQ-10) =================

    @POST("api/poli")
    suspend fun createPoli(
        @Body request: PoliRequest
    ): Response<ApiResponse<PoliDto>>

    @GET("api/poli")
    suspend fun getAllPoli(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<PoliDto>>>

    @PUT("api/poli/{id}")
    suspend fun updatePoli(
        @Path("id") id: Int,
        @Body request: PoliRequest
    ): Response<ApiResponse<PoliDto>>

    @DELETE("api/poli/{id}")
    suspend fun deletePoli(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>

    // ================= PENDAFTARAN & ANTREAN KLINIK (REQ-11 s.d. REQ-15) =================

    @POST("api/pendaftaran")
    suspend fun createPendaftaran(
        @Body request: PendaftaranRequest
    ): Response<ApiResponse<PendaftaranDto>>

    @GET("api/pendaftaran")
    suspend fun getAllPendaftaran(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<PendaftaranDto>>>

    @PATCH("api/pendaftaran/{id}")
    suspend fun updatePendaftaran(
        @Path("id") id: Int,
        @Body request: UpdatePendaftaranRequest
    ): Response<ApiResponse<PendaftaranDto>>

    @DELETE("api/pendaftaran/{id}")
    suspend fun deletePendaftaran(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>
}