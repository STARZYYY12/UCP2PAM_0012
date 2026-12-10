package com.example.ternakku.di

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ternakku.ui.AppProvider

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer belum disiapkan. Bungkus aplikasi dengan AppProvider.")
}
