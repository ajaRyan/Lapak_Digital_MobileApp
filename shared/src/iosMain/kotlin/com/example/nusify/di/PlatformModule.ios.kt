package com.example.nusify.di

import com.example.nusify.core.security.KeyValueStorage
import com.example.nusify.core.security.SecureStorage
import com.example.nusify.features.auth.presentation.GoogleAuthLauncher
import com.example.nusify.features.auth.presentation.IosGoogleAuthLauncher
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { SecureStorage() }
    single<KeyValueStorage> { get<SecureStorage>() }
    single<GoogleAuthLauncher> { IosGoogleAuthLauncher() }
}
