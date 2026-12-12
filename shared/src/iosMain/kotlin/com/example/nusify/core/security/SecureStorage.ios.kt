package com.example.nusify.core.security

import platform.Foundation.NSUserDefaults

/**
 * iOS storage placeholder scoped by key prefix.
 * Production iOS deployments should store sensitive tokens via the Apple Keychain API.
 */
actual class SecureStorage : KeyValueStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual override suspend fun save(key: String, value: String) {
        defaults.setObject(value, forKey = scopedKey(key))
    }

    actual override suspend fun get(key: String): String? {
        return defaults.stringForKey(scopedKey(key))
    }

    actual override suspend fun remove(key: String) {
        defaults.removeObjectForKey(scopedKey(key))
    }

    actual override suspend fun clear() {
        val keys = defaults.dictionaryRepresentation().keys
        for (k in keys) {
            val keyStr = k as? String ?: continue
            if (keyStr.startsWith(KEY_PREFIX)) {
                defaults.removeObjectForKey(keyStr)
            }
        }
    }

    private fun scopedKey(key: String): String = "$KEY_PREFIX$key"

    private companion object {
        const val KEY_PREFIX = "nusify_sec_"
    }
}
