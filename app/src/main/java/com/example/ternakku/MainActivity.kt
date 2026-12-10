package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.presentation.navigation.AppNavHost
import com.example.ternakku.ui.AppProvider
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                val container = (application as TernakKUApplication).container
                AppProvider(container) {
                    AppNavHost()
                }
            }
        }
    }
}
