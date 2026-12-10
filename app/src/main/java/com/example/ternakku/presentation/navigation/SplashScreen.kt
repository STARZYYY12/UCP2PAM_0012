package com.example.ternakku.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer
import com.example.ternakku.presentation.components.LoadingState

@Composable
fun SplashScreen(onSessionReady: (Boolean) -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: SessionViewModel = viewModel(
        factory = SessionViewModel.factory(container.authRepository)
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        if (state !is SessionViewModel.State.Loading) {
            onSessionReady(state is SessionViewModel.State.LoggedIn)
        }
    }

    LoadingState("Memuat sesi...")
}
