package com.example.nusify.core.security

/**
 * Abstraction over key-value storage so domain repositories and token management
 * can be unit tested without Android or iOS platform dependencies.
 */
interface KeyValueStorage {
    suspend fun save(key: String, value: String)
    suspend fun get(key: String): String?
    suspend fun remove(key: String)
    suspend fun clear()
}

expect class SecureStorage : KeyValueStorage {
    override suspend fun save(key: String, value: String)
    override suspend fun get(key: String): String?
    override suspend fun remove(key: String)
    override suspend fun clear()
}
