package com.example.ternakku.domain.model

data class UserSession(
    val token: String,
    val id: String,
    val username: String,
    val email: String?
)
