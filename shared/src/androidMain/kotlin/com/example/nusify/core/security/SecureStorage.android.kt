package com.example.nusify.core.security

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val Context.secureDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nusify_secure_datastore"
)

/**
 * Stores sensitive key-value pairs encrypted with Google Tink AES256-GCM
 * (keyset protected by Android Keystore) inside Jetpack Preferences DataStore,
 * replacing the deprecated androidx.security:security-crypto library.
 */
actual class SecureStorage(context: Context) : KeyValueStorage {
    private val appContext = context.applicationContext

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(appContext, TINK_KEYSET_NAME, TINK_PREFS_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    actual override suspend fun save(key: String, value: String): Unit = withContext(Dispatchers.IO) {
        val ciphertext = aead.encrypt(value.encodeToByteArray(), key.encodeToByteArray())
        val encoded = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        val prefKey = stringPreferencesKey(key)
        appContext.secureDataStore.edit { prefs ->
            prefs[prefKey] = encoded
        }
    }

    actual override suspend fun get(key: String): String? = withContext(Dispatchers.IO) {
        val prefKey = stringPreferencesKey(key)
        val encoded = appContext.secureDataStore.data.first()[prefKey] ?: return@withContext null
        runCatching {
            val ciphertext = Base64.decode(encoded, Base64.NO_WRAP)
            aead.decrypt(ciphertext, key.encodeToByteArray()).decodeToString()
        }.getOrNull()
    }

    actual override suspend fun remove(key: String): Unit = withContext(Dispatchers.IO) {
        val prefKey = stringPreferencesKey(key)
        appContext.secureDataStore.edit { prefs ->
            prefs.remove(prefKey)
        }
    }

    actual override suspend fun clear(): Unit = withContext(Dispatchers.IO) {
        appContext.secureDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private companion object {
        const val TINK_KEYSET_NAME = "nusify_tink_keyset"
        const val TINK_PREFS_NAME = "nusify_tink_keyset_prefs"
        const val MASTER_KEY_URI = "android-keystore://nusify_master_key"
    }
}
