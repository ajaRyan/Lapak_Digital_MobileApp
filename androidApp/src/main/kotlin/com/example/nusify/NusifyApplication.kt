package com.example.nusify

import android.app.Application
import com.example.nusify.di.initAndroidKoin

class NusifyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initAndroidKoin(this)
    }
}
