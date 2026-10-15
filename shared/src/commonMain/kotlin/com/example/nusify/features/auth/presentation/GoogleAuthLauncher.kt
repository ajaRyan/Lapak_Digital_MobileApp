package com.example.nusify.features.auth.presentation

interface GoogleAuthLauncher {
    suspend fun launchSignIn(): Result<String>
}
