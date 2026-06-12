package com.example.securitysystemcompanionapp.feature.connection.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import com.example.securitysystemcompanionapp.core.domain.BleConnectionState
import com.example.securitysystemcompanionapp.feature.connection.data.DeviceRepository
import com.juul.kable.Advertisement
import com.juul.kable.Peripheral
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for managing device scanning and connection
 */
@HiltViewModel
class DeviceScanViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    val connectionState: StateFlow<BleConnectionState> = deviceRepository.getConnectionState()
    val discoveredDevices: StateFlow<List<Advertisement>> = deviceRepository.getDiscoveredDevices()
    val connectedDevice: StateFlow<Peripheral?> = deviceRepository.getConnectedDevice()

    fun startScanning() {
        deviceRepository.startScanning()
        // Connection state will be updated to Scanning/Scanned
    }

    fun stopScanning() {
        deviceRepository.stopScanning()
        // Connection state will be updated to Idle
    }

    fun connectToDevice(device: Advertisement) {
        deviceRepository.connectToDevice(device)
    }

    fun disconnectFromDevice() {
        deviceRepository.disconnectFromDevice()
    }
}