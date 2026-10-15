package com.example.nusify.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun appModules() = listOf(
    platformModule,
    coreModule,
    networkModule,
    featureAuthModule,
    featureCatalogModule
)

fun initKoin(appDeclaration: KoinAppDeclaration? = null) {
    try {
        startKoin {
            appDeclaration?.invoke(this)
            modules(appModules())
        }
    } catch (_: Exception) {
        // Safe when called multiple times across preview or test instances
    }
}
