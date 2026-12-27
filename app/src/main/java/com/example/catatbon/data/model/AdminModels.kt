package com.example.catatbon.data.model

data class AdminCreateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "USER",
    val status: String = "ACTIVE"
)

data class AdminUpdateUserRequest(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val role: String? = null,
    val status: String? = null
)