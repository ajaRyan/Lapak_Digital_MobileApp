package com.example.nusify.di

import com.example.nusify.core.network.KtorClientFactory
import com.example.nusify.core.network.TokenManager
import com.example.nusify.core.network.createPlatformHttpEngine
import org.koin.dsl.module

val networkModule = module {
    single { TokenManager(get()) }
    single { createPlatformHttpEngine() }
    single { KtorClientFactory.create(get(), get()) }
}
