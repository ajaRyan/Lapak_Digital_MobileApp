package com.example.nusify.di

import android.content.Context
import org.koin.dsl.module

fun initAndroidKoin(context: Context) {
    initKoin {
        modules(
            module {
                single<Context> { context.applicationContext }
            }
        )
    }
}
