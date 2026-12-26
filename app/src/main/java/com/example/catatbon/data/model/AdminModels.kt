package com.example.catatbon.data.model

data class AdminCreateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "USER",
    val status: String = "ACTIVE"
)
