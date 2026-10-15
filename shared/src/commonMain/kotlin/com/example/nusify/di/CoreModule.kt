package com.example.nusify.di

import com.example.nusify.core.common.dispatcher.AppDispatchers
import org.koin.dsl.module

val coreModule = module {
    single { AppDispatchers() }
}
