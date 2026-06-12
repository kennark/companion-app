package com.example.securitysystemcompanionapp.feature.sensordata.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemCommandType
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemStatus
import com.example.securitysystemcompanionapp.core.utils.toSecuritySystemStatus
import com.example.securitysystemcompanionapp.core.domain.BleConnectionState
import com.example.securitysystemcompanionapp.feature.sensordata.data.DataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SensorDataViewModel @Inject constructor(
    private val dataRepository: DataRepository
) : ViewModel() {

    val connectionState: StateFlow<BleConnectionState?> = dataRepository.getConnectionState()

    val isConnected: StateFlow<Boolean> = MutableStateFlow(false).apply {
        viewModelScope.launch {
            connectionState.collect { state ->
                value = state == BleConnectionState.Connected
            }
        }
    }.asStateFlow()

    private val _status = MutableStateFlow<SecuritySystemStatus?>(null)
    val status: StateFlow<SecuritySystemStatus?> = _status.asStateFlow()

    var statusJob: Job? = null


    /**
     * Send a command to the device.
     */
    fun sendCommand(command: SecuritySystemCommandType) {
        dataRepository.sendCommandToDevice(command)
    }


    /**
     * Get the current status of the device.
     */
    fun refreshCurrentStatus() {
        viewModelScope.launch {
            _status.value = dataRepository.readDeviceStatus()
        }
    }

    /**
     * Subscribe to device status updates using the ViewModel's coroutine scope
     */
    fun subscribeToStatusUpdates() {
        statusJob = viewModelScope.launch {
            dataRepository.getStatusFlow().collect { bytes ->
                _status.value = bytes.toSecuritySystemStatus()
            }
        }
    }

    /**
     * Unsubscribe from device status updates.
     */
    fun unsubscribeFromStatusUpdates() {
        statusJob?.cancel()
    }

    /**
     * Cancel statusJob when the ViewModel is destroyed.
     */
    override fun onCleared() {
        unsubscribeFromStatusUpdates()
        super.onCleared()
    }


}


