package com.example.ternakku.util

import com.example.ternakku.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SessionManager(
    private val authRepository: AuthRepository
) {
    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    suspend fun handleException(exception: Exception) {
        if (exception.isAuthError()) {
            authRepository.logout()
            _sessionExpired.emit(Unit)
        }
    }
}
