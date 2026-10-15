package com.example.nusify.core.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

actual fun createPlatformHttpEngine(): HttpClientEngine {
    return Darwin.create {
        configureRequest {
            setTimeoutInterval(30.0)
            setAllowsCellularAccess(true)
        }
    }
}
