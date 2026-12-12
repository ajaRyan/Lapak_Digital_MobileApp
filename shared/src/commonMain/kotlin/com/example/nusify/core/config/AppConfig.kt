package com.example.nusify.core.config

/**
 * Explicit runtime configuration for API endpoints and client identifiers.
 * Replaces XOR-obfuscated byte arrays with transparent, configurable defaults.
 */
object AppConfig {
    const val DEFAULT_BASE_URL: String = "https://fakestoreapi.com"
    const val DEFAULT_GOOGLE_CLIENT_ID_PLACEHOLDER: String =
        "REPLACE_WITH_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com"

    @kotlin.concurrent.Volatile
    var baseUrl: String = DEFAULT_BASE_URL
        private set

    @kotlin.concurrent.Volatile
    var googleServerClientId: String = DEFAULT_GOOGLE_CLIENT_ID_PLACEHOLDER
        private set

    fun configure(baseUrl: String? = null, googleServerClientId: String? = null) {
        if (!baseUrl.isNullOrBlank()) {
            this.baseUrl = baseUrl.trimEnd('/')
        }
        if (!googleServerClientId.isNullOrBlank()) {
            this.googleServerClientId = googleServerClientId.trim()
        }
    }

    fun isGoogleSignInConfigured(): Boolean =
        googleServerClientId.isNotBlank() &&
            !googleServerClientId.startsWith("REPLACE_WITH_")
}
