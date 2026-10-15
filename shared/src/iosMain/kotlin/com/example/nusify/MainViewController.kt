package com.example.nusify

import androidx.compose.ui.window.ComposeUIViewController
import com.example.nusify.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) {
    App()
}