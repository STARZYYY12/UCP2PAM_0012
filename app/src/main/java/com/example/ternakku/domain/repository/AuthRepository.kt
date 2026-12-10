package com.example.ternakku.domain.repository

import com.example.ternakku.domain.model.UserSession

interface AuthRepository {
    suspend fun login(email: String, password: String): UserSession
    suspend fun session(): UserSession?
    suspend fun logout()
}
