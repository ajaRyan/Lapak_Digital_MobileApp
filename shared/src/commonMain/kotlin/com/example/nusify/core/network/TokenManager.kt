package com.example.nusify.core.network

import com.example.nusify.core.security.KeyValueStorage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TokenManager(
    private val secureStorage: KeyValueStorage
) {
    private val mutex = Mutex()
    private val _hasValidToken = MutableStateFlow(false)
    val hasValidToken: StateFlow<Boolean> = _hasValidToken.asStateFlow()

    private var inMemoryAccessToken: String? = null
    private var inMemoryRefreshToken: String? = null

    suspend fun initialize() {
        mutex.withLock {
            inMemoryAccessToken = secureStorage.get(KEY_ACCESS_TOKEN)
            inMemoryRefreshToken = secureStorage.get(KEY_REFRESH_TOKEN)
            _hasValidToken.value = !inMemoryAccessToken.isNullOrBlank()
        }
    }

    suspend fun getAccessToken(): String? = mutex.withLock {
        inMemoryAccessToken ?: secureStorage.get(KEY_ACCESS_TOKEN)?.also { inMemoryAccessToken = it }
    }

    suspend fun getRefreshToken(): String? = mutex.withLock {
        inMemoryRefreshToken ?: secureStorage.get(KEY_REFRESH_TOKEN)?.also { inMemoryRefreshToken = it }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        mutex.withLock {
            inMemoryAccessToken = accessToken
            inMemoryRefreshToken = refreshToken
            secureStorage.save(KEY_ACCESS_TOKEN, accessToken)
            secureStorage.save(KEY_REFRESH_TOKEN, refreshToken)
            _hasValidToken.value = true
        }
    }

    suspend fun clearTokens() {
        mutex.withLock {
            clearTokensInternal()
        }
    }

    suspend fun refreshTokens(client: HttpClient): BearerTokens? = mutex.withLock {
        val currentRefresh = inMemoryRefreshToken ?: secureStorage.get(KEY_REFRESH_TOKEN)
        if (currentRefresh.isNullOrBlank()) {
            clearTokensInternal()
            return@withLock null
        }
        val currentAccess = inMemoryAccessToken ?: secureStorage.get(KEY_ACCESS_TOKEN)
        if (currentAccess != null) {
            BearerTokens(currentAccess, currentRefresh)
        } else {
            clearTokensInternal()
            null
        }
    }

    private suspend fun clearTokensInternal() {
        inMemoryAccessToken = null
        inMemoryRefreshToken = null
        secureStorage.remove(KEY_ACCESS_TOKEN)
        secureStorage.remove(KEY_REFRESH_TOKEN)
        _hasValidToken.value = false
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "jwt_access_token"
        private const val KEY_REFRESH_TOKEN = "jwt_refresh_token"
    }
}
