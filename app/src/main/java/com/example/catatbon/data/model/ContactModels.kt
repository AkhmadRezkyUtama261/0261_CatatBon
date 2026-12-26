package com.example.catatbon.data.model

import com.google.gson.annotations.SerializedName

data class ContactDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val name: String,
    val address: String,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ContactRequest(
    val name: String,
    val address: String,
    @SerializedName("phone_number") val phoneNumber: String
)
