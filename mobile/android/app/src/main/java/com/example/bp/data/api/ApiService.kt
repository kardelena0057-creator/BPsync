package com.example.bp.data.api

import com.example.bp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Map<String, Any>>

    // Dashboard
    @GET("dashboard/summary")
    suspend fun getDashboardSummary(
        @Header("Authorization") token: String
    ): Response<DashboardResponse>

    // Readings
    @GET("readings")
    suspend fun getReadings(
        @Header("Authorization") token: String
    ): Response<HealthReadingsResponse>

    @POST("readings")
    suspend fun addReading(
        @Header("Authorization") token: String,
        @Body reading: HealthReadingCreate
    ): Response<Map<String, Any>>

    // Trends
    @GET("trends")
    suspend fun getTrends(
        @Header("Authorization") token: String
    ): Response<TrendResponse>

    // Profile
    @GET("profile")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): Response<ProfileResponse>

    @PUT("profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body profile: ProfileUpdateRequest
    ): Response<ProfileResponse>
}
