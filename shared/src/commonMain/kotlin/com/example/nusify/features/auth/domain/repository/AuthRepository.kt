package com.example.nusify.features.auth.domain.repository

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.auth.domain.model.UserProfile
import com.example.nusify.features.auth.domain.model.UserSession
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val sessionState: StateFlow<UserSession>
    suspend fun loginWithGoogle(idToken: String): NetworkResult<UserProfile>
    suspend fun logout(): NetworkResult<Unit>
    suspend fun getProfile(): NetworkResult<UserProfile>
    suspend fun restoreSession(): Boolean
}
