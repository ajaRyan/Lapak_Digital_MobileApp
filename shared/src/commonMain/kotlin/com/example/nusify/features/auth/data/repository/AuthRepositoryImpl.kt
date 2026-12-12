package com.example.nusify.features.auth.data.repository

import com.example.nusify.core.common.dispatcher.AppDispatchers
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.core.network.TokenManager
import com.example.nusify.core.security.KeyValueStorage
import com.example.nusify.features.auth.data.remote.AuthRemoteDataSource
import com.example.nusify.features.auth.domain.model.UserProfile
import com.example.nusify.features.auth.domain.model.UserSession
import com.example.nusify.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val tokenManager: TokenManager,
    private val secureStorage: KeyValueStorage,
    private val dispatchers: AppDispatchers
) : AuthRepository {

    private val _sessionState = MutableStateFlow(UserSession())
    override val sessionState: StateFlow<UserSession> = _sessionState.asStateFlow()

    override suspend fun loginWithGoogle(idToken: String): NetworkResult<UserProfile> = withContext(dispatchers.io) {
        when (val result = remoteDataSource.exchangeGoogleToken(idToken)) {
            is NetworkResult.Success -> {
                val (tokens, userDto) = result.data
                tokenManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                secureStorage.save(KEY_USER_ID, userDto.id)
                secureStorage.save(KEY_USER_EMAIL, userDto.email)
                secureStorage.save(KEY_USER_NAME, userDto.name)
                userDto.avatarUrl?.let { secureStorage.save(KEY_USER_AVATAR, it) }

                val user = UserProfile(
                    id = userDto.id,
                    email = userDto.email,
                    name = userDto.name,
                    avatarUrl = userDto.avatarUrl
                )
                _sessionState.value = UserSession(user = user, isAuthenticated = true)
                NetworkResult.Success(user)
            }
            is NetworkResult.Error -> result
            is NetworkResult.Loading -> NetworkResult.Loading
        }
    }

    override suspend fun logout(): NetworkResult<Unit> = withContext(dispatchers.io) {
        tokenManager.clearTokens()
        secureStorage.remove(KEY_USER_ID)
        secureStorage.remove(KEY_USER_EMAIL)
        secureStorage.remove(KEY_USER_NAME)
        secureStorage.remove(KEY_USER_AVATAR)
        _sessionState.value = UserSession(user = null, isAuthenticated = false)
        NetworkResult.Success(Unit)
    }

    override suspend fun getProfile(): NetworkResult<UserProfile> = withContext(dispatchers.io) {
        val current = _sessionState.value.user
        if (current != null) {
            return@withContext NetworkResult.Success(current)
        }
        val restored = restoreSession()
        val user = _sessionState.value.user
        if (restored && user != null) {
            NetworkResult.Success(user)
        } else {
            NetworkResult.Error(message = "User is not logged in")
        }
    }

    override suspend fun restoreSession(): Boolean = withContext(dispatchers.io) {
        tokenManager.initialize()
        val hasToken = tokenManager.hasValidToken.value
        val userId = secureStorage.get(KEY_USER_ID)
        val email = secureStorage.get(KEY_USER_EMAIL)
        val name = secureStorage.get(KEY_USER_NAME)
        val avatar = secureStorage.get(KEY_USER_AVATAR)

        if (hasToken && userId != null && email != null && name != null) {
            _sessionState.value = UserSession(
                user = UserProfile(id = userId, email = email, name = name, avatarUrl = avatar),
                isAuthenticated = true
            )
            true
        } else {
            false
        }
    }

    companion object {
        private const val KEY_USER_ID = "session_user_id"
        private const val KEY_USER_EMAIL = "session_user_email"
        private const val KEY_USER_NAME = "session_user_name"
        private const val KEY_USER_AVATAR = "session_user_avatar"
    }
}
