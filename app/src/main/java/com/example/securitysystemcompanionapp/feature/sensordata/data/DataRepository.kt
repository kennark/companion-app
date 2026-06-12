package com.example.securitysystemcompanionapp.feature.sensordata.data

import com.example.securitysystemcompanionapp.core.device.SecuritySystem
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemCommandType
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemStatus
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@ViewModelScoped
class DataRepository @Inject constructor(
    private val device: SecuritySystem
) {

    /**
     * Send a command to the device.
     */
    fun sendCommandToDevice(command: SecuritySystemCommandType) {
        device.sendCommand(command)
    }

    /**
     * Read and return status as SecuritySystemStatus.
     */
    suspend fun readDeviceStatus(): SecuritySystemStatus? {
        return device.readStatus()
    }

    /**
     * Get the status flow from the device.
     */
    fun getStatusFlow(): Flow<ByteArray> {
        return device.getStatusFlow()
    }

    fun getConnectionState() = device.getConnectionState()

}