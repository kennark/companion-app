package com.example.securitysystemcompanionapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BleCompanionApplication : Application() {

    companion object {
        private var instance: BleCompanionApplication? = null

        fun getInstance(): BleCompanionApplication {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}

