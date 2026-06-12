package com.example.securitysystemcompanionapp.feature.settings.ui

import androidx.lifecycle.ViewModel
import com.example.securitysystemcompanionapp.feature.settings.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {
    val connectionState = repository.getConnectionState()
}