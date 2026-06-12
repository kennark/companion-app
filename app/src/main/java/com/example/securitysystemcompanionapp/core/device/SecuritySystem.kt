package com.example.securitysystemcompanionapp.core.device

import com.example.securitysystemcompanionapp.core.ble.BleManager
import com.example.securitysystemcompanionapp.core.domain.BleConstants
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemCommandType
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemStatus
import com.example.securitysystemcompanionapp.core.utils.toByteArray
import com.example.securitysystemcompanionapp.core.utils.toSecuritySystemStatus
import com.juul.kable.Characteristic
import com.juul.kable.characteristicOf
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
private val baseServiceUuid = Uuid.parse("0000abcd-0000-1000-8000-00805f9b34fb")

@OptIn(ExperimentalUuidApi::class)
private val commandCharacteristic = characteristicOf(
    BleConstants.SECURITY_SYSTEM_SERVICE,
    BleConstants.COMMAND_CHARACTERISTIC
)

@OptIn(ExperimentalUuidApi::class)
private val statusCharacteristic = characteristicOf(
    BleConstants.SECURITY_SYSTEM_SERVICE,
    BleConstants.STATUS_CHARACTERISTIC
)


/**
 * Class for sending and receiving data from the device. Using BleManager to manage the connection and data transfer.
 */
class SecuritySystem @Inject constructor(private val bleManager: BleManager) {

    /**
     * Send a command to the device. The command is sent as a byte array on the specified characteristic.
     */
    fun sendCommand(command: SecuritySystemCommandType) {
        val commandData = command.toByteArray()

        bleManager.write(commandCharacteristic, commandData)
    }


    /**
     * Send a command to read data from a characteristic.
     */
    suspend fun readData(characteristic: Characteristic): SecuritySystemStatus? {
        return bleManager.read(characteristic).toSecuritySystemStatus()
    }

    /**
     * Read the current status of the device.
     */
    suspend fun readStatus(): SecuritySystemStatus? {
        return bleManager.read(statusCharacteristic).toSecuritySystemStatus()
    }

    /**
     * Subscribe to notifications on a characteristic.
     */
    fun getStatusFlow(): Flow<ByteArray> {
        return bleManager.observe(statusCharacteristic)
    }

    fun getConnectionState() = bleManager.state

}