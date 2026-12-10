package com.example.ternakku.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ternakku.di.AppContainer
import com.example.ternakku.di.LocalAppContainer

@Composable
fun AppProvider(
    container: AppContainer,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppContainer provides container) {
        content()
    }
}
