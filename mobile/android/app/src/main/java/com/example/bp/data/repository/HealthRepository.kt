package com.example.bp.data.repository

import com.example.bp.data.api.ApiService
import com.example.bp.data.model.DashboardSummaryDto
import com.example.bp.data.model.HealthReadingDto
import com.example.bp.data.model.TrendDataDto

class HealthRepository(private val api: ApiService) {

    private fun bearerToken(token: String) = "Bearer $token"

    suspend fun getDashboardSummary(token: String): Result<DashboardSummaryDto> {
        return try {
            val response = api.getDashboardSummary(bearerToken(token))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && body.summary != null) {
                    Result.Success(body.summary)
                } else {
                    Result.Error(body.message ?: "Dashboard verisi alınamadı")
                }
            } else {
                Result.Error("Dashboard yüklenemedi: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Bağlantı hatası")
        }
    }

    suspend fun getReadings(token: String): Result<List<HealthReadingDto>> {
        return try {
            val response = api.getReadings(bearerToken(token))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.Success(body.readings)
                } else {
                    Result.Error(body.message ?: "Ölçümler alınamadı")
                }
            } else {
                Result.Error("Ölçümler yüklenemedi: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Bağlantı hatası")
        }
    }

    suspend fun getTrends(token: String): Result<List<TrendDataDto>> {
        return try {
            val response = api.getTrends(bearerToken(token))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.Success(body.trends)
                } else {
                    Result.Error(body.message ?: "Trendler alınamadı")
                }
            } else {
                Result.Error("Trendler yüklenemedi: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Bağlantı hatası")
        }
    }
}
