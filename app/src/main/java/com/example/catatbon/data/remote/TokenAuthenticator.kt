package com.example.catatbon.data.remote

import com.example.catatbon.data.local.TokenManager
import com.example.catatbon.data.model.ApiResponse
import com.example.catatbon.data.model.RefreshData
import com.example.catatbon.data.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApiService {
    @POST("auth/refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiService: RefreshApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(this) {
            val currentAccessToken = tokenManager.getAccessToken()
            val requestAuthHeader = response.request.header("Authorization")

            if (!currentAccessToken.isNullOrBlank() && requestAuthHeader != "Bearer $currentAccessToken") {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.notifySessionExpired()
                return null
            }

            return try {
                val refreshResponse = refreshApiService.refreshSync(RefreshRequest(refreshToken)).execute()
                val body = refreshResponse.body()
                if (refreshResponse.isSuccessful && body != null && body.success && body.data != null) {
                    tokenManager.updateTokens(body.data.accessToken, body.data.refreshToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.data.accessToken}")
                        .build()
                } else {
                    tokenManager.notifySessionExpired()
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