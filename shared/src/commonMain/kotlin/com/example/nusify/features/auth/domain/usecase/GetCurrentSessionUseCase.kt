package com.example.nusify.features.auth.domain.usecase

import com.example.nusify.features.auth.domain.model.UserSession
import com.example.nusify.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class GetCurrentSessionUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): StateFlow<UserSession> = repository.sessionState
    suspend fun restore(): Boolean = repository.restoreSession()
}
