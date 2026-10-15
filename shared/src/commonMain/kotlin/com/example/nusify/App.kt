package com.example.nusify

import androidx.compose.runtime.Composable
import com.example.nusify.core.designsystem.theme.NusifyTheme
import com.example.nusify.navigation.AppNavigation
import org.koin.compose.KoinContext

@Composable
fun App() {
    KoinContext {
        NusifyTheme {
            AppNavigation()
        }
    }
}