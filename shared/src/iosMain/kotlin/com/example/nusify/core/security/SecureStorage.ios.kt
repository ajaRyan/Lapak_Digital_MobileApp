package com.example.nusify.core.security

import platform.Foundation.NSUserDefaults

actual class SecureStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual suspend fun save(key: String, value: String) {
        defaults.setObject(value, forKey = key)
        defaults.synchronize()
    }

    actual suspend fun get(key: String): String? {
        return defaults.stringForKey(key)
    }

    actual suspend fun remove(key: String) {
        defaults.removeObjectForKey(key)
        defaults.synchronize()
    }

    actual suspend fun clear() {
        val keys = defaults.dictionaryRepresentation().keys
        for (k in keys) {
            val keyStr = k as? String ?: continue
            defaults.removeObjectForKey(keyStr)
        }
        defaults.synchronize()
    }
}
