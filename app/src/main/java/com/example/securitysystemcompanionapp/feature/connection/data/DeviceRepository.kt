package com.example.securitysystemcompanionapp.feature.connection.data

import com.example.securitysystemcompanionapp.core.ble.BleManager
import com.juul.kable.Advertisement
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing device connections, such as connecting to a device,
 * disconnecting, saving the paired device to database, and retrieving the currently connected device.
 */
@Singleton
class DeviceRepository @Inject constructor(private val bleManager: BleManager) {

    fun getConnectedDevice() = bleManager.connectedDevice

    fun connectToDevice(advertisement: Advertisement) {
        bleManager.connect(advertisement)
    }

    fun disconnectFromDevice() {
        bleManager.stopConnection()
    }

    /**
     * Start scanning for devices.
     */
    fun startScanning() {
        bleManager.startScanning()
    }

    /**
     * Stop scanning for devices.
     */
    fun stopScanning() {
        bleManager.stopScanning()
    }

    /**
     * Get the list of discovered devices.
     */
    fun getDiscoveredDevices() = bleManager.discoveredDevices

    /**
     * Get the state of BLE manager.
     */
    fun getConnectionState() = bleManager.state

}