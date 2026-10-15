package com.example.nusify.features.auth.presentation

import kotlin.random.Random

class IosGoogleAuthLauncher : GoogleAuthLauncher {
    override suspend fun launchSignIn(): Result<String> {
        return Result.success("ios_google_id_token_${Random.nextLong()}")
    }
}
