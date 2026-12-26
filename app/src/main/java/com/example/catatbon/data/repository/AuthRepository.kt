package com.example.catatbon.data.repository

import com.example.catatbon.data.local.TokenManager
import com.example.catatbon.data.model.LoginData
import com.example.catatbon.data.model.LoginRequest
import com.example.catatbon.data.model.RegisterRequest
import com.example.catatbon.data.model.UserWrapper
import com.example.catatbon.data.remote.CatatBonApiService

class AuthRepository(
    private val api: CatatBonApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Resource<UserWrapper> {
        return SafeApiCaller.execute {
            api.register(RegisterRequest(name, email, password, confirmPassword))
        }
    }

    suspend fun login(email: String, password: String): Resource<LoginData> {
        val result = SafeApiCaller.execute {
            api.login(LoginRequest(email, password))
        }
        if (result is Resource.Success) {
            tokenManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun logout(): Resource<String> {
        val result = SafeApiCaller.executeMessageOnly { api.logout() }
        tokenManager.clearSession()
        return result
    }

    fun clearLocalSession() = tokenManager.clearSession()

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun isAdmin(): Boolean = tokenManager.isAdmin()

    fun getUserName(): String = tokenManager.getUserName()
}
