package com.example.airesumescreener.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class RegisterRequest(
    val name:     String,
    val email:    String,
    val company:  String,
    val password: String
)

data class LoginRequest(
    val email:    String,
    val password: String
)

data class AuthUser(
    val id:      String,
    val name:    String,
    val email:   String,
    val company: String
)

data class TokenResponse(
    val access_token: String,
    val token_type:   String,
    val user:         AuthUser
)

data class UserProfile(
    val id:         String,
    val name:       String,
    val email:      String,
    val company:    String,
    val created_at: String
)

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<TokenResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>

    @GET("auth/me")
    suspend fun getProfile(@Header("Authorization") token: String): Response<UserProfile>
}
