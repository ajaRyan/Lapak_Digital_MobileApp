package com.example.nusify.core.network

import com.example.nusify.core.security.PinningConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.CertificatePinner
import java.util.concurrent.TimeUnit

actual fun createPlatformHttpEngine(): HttpClientEngine {
    return OkHttp.create {
        config {
            connectTimeout(15, TimeUnit.SECONDS)
            readTimeout(30, TimeUnit.SECONDS)
            writeTimeout(30, TimeUnit.SECONDS)
            retryOnConnectionFailure(true)

            val pinnerBuilder = CertificatePinner.Builder()
            PinningConfig.PINS.forEach { pin ->
                pinnerBuilder.add(PinningConfig.HOSTNAME, pin)
                pinnerBuilder.add("*.${PinningConfig.HOSTNAME}", pin)
            }
            certificatePinner(pinnerBuilder.build())
        }
    }
}
