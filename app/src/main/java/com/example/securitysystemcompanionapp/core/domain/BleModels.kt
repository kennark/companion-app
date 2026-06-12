package com.example.securitysystemcompanionapp.core.domain

/**
 * Represents the connection state to a BLE device
 */
sealed class BleConnectionState {
    data object Idle : BleConnectionState()
    data object Scanning : BleConnectionState()
    data object Scanned : BleConnectionState()
    data object Connecting : BleConnectionState()
    data object Connected : BleConnectionState()
    data object Disconnected : BleConnectionState()
    data class Error(val errorMessage: String) : BleConnectionState()
}

