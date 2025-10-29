package com.jdacodes.apikeyrotation

import android.app.Application
import com.google.crypto.tink.config.TinkConfig

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TinkConfig.register() // Initialize Tink registry
    }
}