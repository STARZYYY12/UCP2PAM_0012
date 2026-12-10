package com.example.ternakku.data.repository

import com.example.ternakku.data.local.AuthDataStore
import com.example.ternakku.data.model.LoginRequestDto
import com.example.ternakku.data.remote.AuthApi
import com.example.ternakku.domain.model.UserSession
import com.example.ternakku.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val authDataStore: AuthDataStore
) : AuthRepository {
    override suspend fun login(email: String, password: String): UserSession {
        val response = api.login(LoginRequestDto(email = email, password = password))
        val session = UserSession(
            token = response.token,
            id = response.user.id,
            username = response.user.username,
            email = email
        )
        authDataStore.saveSession(session)
        return session
    }

    override suspend fun session(): UserSession? = authDataStore.session.first()

    override suspend fun logout() {
        authDataStore.clear()
    }
}
