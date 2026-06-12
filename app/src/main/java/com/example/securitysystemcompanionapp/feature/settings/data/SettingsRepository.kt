package com.example.securitysystemcompanionapp.feature.settings.data

import com.example.securitysystemcompanionapp.core.device.SecuritySystem
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

@ViewModelScoped
class SettingsRepository @Inject constructor(
    private val device: SecuritySystem
) {

    fun getConnectionState() = device.getConnectionState()


}