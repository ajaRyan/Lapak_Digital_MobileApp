package com.example.nusify.features.auth.domain.usecase

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.auth.domain.model.UserProfile
import com.example.nusify.features.auth.domain.repository.AuthRepository

class LoginWithGoogleUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): NetworkResult<UserProfile> {
        if (idToken.isBlank()) {
            return NetworkResult.Error(message = "Invalid Google ID token")
        }
        return repository.loginWithGoogle(idToken)
    }
}
