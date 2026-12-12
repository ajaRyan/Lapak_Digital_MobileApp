package com.example.nusify.di

import android.content.Context
import com.example.nusify.core.security.KeyValueStorage
import com.example.nusify.core.security.SecureStorage
import com.example.nusify.features.auth.presentation.AndroidGoogleAuthLauncher
import com.example.nusify.features.auth.presentation.GoogleAuthLauncher
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { SecureStorage(get<Context>()) }
    single<KeyValueStorage> { get<SecureStorage>() }
    single<GoogleAuthLauncher> { AndroidGoogleAuthLauncher(get<Context>()) }
}
