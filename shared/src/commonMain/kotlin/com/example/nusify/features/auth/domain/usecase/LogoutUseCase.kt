package com.example.nusify.features.auth.domain.usecase

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.auth.domain.repository.AuthRepository

class LogoutUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): NetworkResult<Unit> = repository.logout()
}
