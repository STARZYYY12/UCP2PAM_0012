package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.AuthDataStore
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepositoryImpl
import com.example.ternakku.data.repository.HewanRepositoryImpl
import com.example.ternakku.domain.repository.AuthRepository
import com.example.ternakku.domain.repository.HewanRepository
import com.example.ternakku.util.SessionManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val authDataStore: AuthDataStore = AuthDataStore(appContext)
    private val retrofitClient = RetrofitClient(authDataStore)

    val authRepository: AuthRepository = AuthRepositoryImpl(
        api = retrofitClient.authApi,
        authDataStore = authDataStore
    )

    val sessionManager: SessionManager = SessionManager(authRepository)

    val hewanRepository: HewanRepository = HewanRepositoryImpl(
        api = retrofitClient.hewanApi,
        sessionManager = sessionManager
    )
}
