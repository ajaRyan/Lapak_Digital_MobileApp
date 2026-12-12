package com.example.nusify

import com.example.nusify.core.network.TokenManager
import com.example.nusify.core.security.KeyValueStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class InMemoryKeyValueStorage : KeyValueStorage {
    private val store = mutableMapOf<String, String>()

    override suspend fun save(key: String, value: String) {
        store[key] = value
    }

    override suspend fun get(key: String): String? = store[key]

    override suspend fun remove(key: String) {
        store.remove(key)
    }

    override suspend fun clear() {
        store.clear()
    }

    fun snapshot(): Map<String, String> = store.toMap()
}

class TokenManagerTest {

    @Test
    fun initialize_reflectsEmptyOrSavedTokenState() = runTest {
        val storage = InMemoryKeyValueStorage()
        val manager = TokenManager(storage)

        manager.initialize()
        assertFalse(manager.hasValidToken.value)
        assertNull(manager.getAccessToken())

        manager.saveTokens("access-123", "refresh-456")
        assertTrue(manager.hasValidToken.value)
        assertEquals("access-123", manager.getAccessToken())
        assertEquals("refresh-456", manager.getRefreshToken())

        // Re-initializing a fresh TokenManager restores persisted tokens
        val restored = TokenManager(storage)
        restored.initialize()
        assertTrue(restored.hasValidToken.value)
        assertEquals("access-123", restored.getAccessToken())
    }

    @Test
    fun clearTokens_removesCredentialsFromMemoryAndStorage() = runTest {
        val storage = InMemoryKeyValueStorage()
        val manager = TokenManager(storage)

        manager.saveTokens("access-abc", "refresh-def")
        manager.clearTokens()

        assertFalse(manager.hasValidToken.value)
        assertNull(manager.getAccessToken())
        assertNull(manager.getRefreshToken())
        assertTrue(storage.snapshot().isEmpty())
    }

    @Test
    fun refreshTokens_returnsBearerWhenValidAndClearsWhenMissingRefresh() = runTest {
        val storage = InMemoryKeyValueStorage()
        val manager = TokenManager(storage)
        val dummyClient = HttpClient(MockEngine { respondOk("{}") })

        manager.saveTokens("access-1", "refresh-1")
        val refreshed = manager.refreshTokens(dummyClient)
        assertNotNull(refreshed)
        assertEquals("access-1", refreshed.accessToken)
        assertEquals("refresh-1", refreshed.refreshToken)

        storage.remove("jwt_refresh_token")
        val managerWithoutRefresh = TokenManager(storage)
        managerWithoutRefresh.initialize()
        assertNull(managerWithoutRefresh.refreshTokens(dummyClient))
        assertFalse(managerWithoutRefresh.hasValidToken.value)
    }
}
