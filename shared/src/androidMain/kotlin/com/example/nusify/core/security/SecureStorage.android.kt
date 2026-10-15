package com.example.nusify.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual class SecureStorage(context: Context) {
    private val sharedPreferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "nusify_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    actual suspend fun save(key: String, value: String): Unit = withContext(Dispatchers.IO) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    actual suspend fun get(key: String): String? = withContext(Dispatchers.IO) {
        sharedPreferences.getString(key, null)
    }

    actual suspend fun remove(key: String): Unit = withContext(Dispatchers.IO) {
        sharedPreferences.edit().remove(key).apply()
    }

    actual suspend fun clear(): Unit = withContext(Dispatchers.IO) {
        sharedPreferences.edit().clear().apply()
    }
}
