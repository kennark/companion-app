package com.example.securitysystemcompanionapp.core.ble

import android.content.Context
import android.util.Log
import com.example.securitysystemcompanionapp.core.domain.BleConnectionState
import com.juul.kable.Advertisement
import com.juul.kable.Characteristic
import com.juul.kable.Filter
import com.juul.kable.Identifier
import com.juul.kable.Peripheral
import com.juul.kable.PlatformAdvertisement
import com.juul.kable.Scanner
import com.juul.kable.logs.Logging
import com.juul.kable.State
import com.juul.kable.WriteType
import com.juul.kable.logs.SystemLogEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.ExperimentalUuidApi

@Singleton
class BleManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    // This scope lives as long as the app process — not tied to any screen
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val dataScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var peripheral: Peripheral? = null

    private val _state = MutableStateFlow<BleConnectionState>(BleConnectionState.Idle)
    val state: StateFlow<BleConnectionState> = _state.asStateFlow()

    // The connected device — any screen can observe this
    private val _connectedDevice = MutableStateFlow<Peripheral?>(null)
    val connectedDevice: StateFlow<Peripheral?> = _connectedDevice.asStateFlow()


    private val found = mutableMapOf<Identifier, PlatformAdvertisement>()
    private val _discoveredDevices = MutableStateFlow<List<PlatformAdvertisement>>(emptyList())
    val discoveredDevices: StateFlow<List<Advertisement>> = _discoveredDevices.asStateFlow()

    private var connectionJob: Job? = null

    private val tag = "BleManager"

    private val scanner = Scanner {
        logging {
            engine = SystemLogEngine
            level = Logging.Level.Warnings
        }
        filters {
            match { name = Filter.Name.Exact("EBike_Security") }
        }
    }

    fun startScanning() {
        if ((_state.value !is BleConnectionState.Idle && _state.value !is BleConnectionState.Scanned) ||
            connectionJob?.isActive == true) {
            Log.d(tag, "Already scanning or connected")
            return
        }

        Log.d(tag, "Starting BLE scan...")


        connectionJob?.cancel()

        connectionJob = scope.launch {
            try {
                clearDeviceList()
                _state.value = BleConnectionState.Scanning
                withTimeout(10.seconds) {
                    scanner
                        .advertisements
                        .collect { advertisement ->
                            found[advertisement.identifier] = advertisement
                            _discoveredDevices.value = found.values.toList()
                            Log.d("BLE", "Discovered device: ${advertisement.name} (${advertisement.address})")
                        }
                }
            }
            catch (e: Exception) {
                Log.e(tag, "Error during scanning: ${e.message}")
            }
            finally {
                _state.value = BleConnectionState.Scanned
                Log.d(tag, "BLE scan complete. Found ${found.size} device(s).")
            }
        }
    }

    fun stopScanning() {
        if (_state.value !is BleConnectionState.Scanning && connectionJob?.isActive != true) {
            Log.d(tag, "Not currently scanning")
            return
        }
        Log.d(tag, "Stopping BLE scan...")
        connectionJob?.cancel()
        _state.value = BleConnectionState.Idle
    }

    fun connect(advertisement: Advertisement) {
        connectionJob?.cancel()
        clearDeviceList()
        connectionJob = scope.launch {
            peripheral = Peripheral(advertisement) {
                logging { level = Logging.Level.Events }
            }

            // Mirror KaBLE state into our own state flow
            launch {
                peripheral!!.state.collect { state ->
                    _state.value = when (state) {
                        is State.Connected    -> {
                            _connectedDevice.value = peripheral
                            BleConnectionState.Connected
                        }

                        is State.Connecting   -> BleConnectionState.Connecting
                        is State.Disconnected -> {
                            _connectedDevice.value = null
                            BleConnectionState.Disconnected
                        }

                        else -> {}
                    } as BleConnectionState
                }
            }

            peripheral!!.connect() // suspends here, auto-reconnects on drop
        }
    }

    fun stopConnection() {
        connectionJob?.cancel()
        scope.launch {
            peripheral?.disconnect()
            peripheral = null
            _connectedDevice.value = null
            _state.value = BleConnectionState.Idle
        }
    }

    private fun clearDeviceList() {
        found.clear()
        _discoveredDevices.value = emptyList()
    }

    @OptIn(ExperimentalUuidApi::class)
    fun write(characteristic: Characteristic, data: ByteArray) {
        if (_state.value is BleConnectionState.Connected) {
            dataScope.launch {
                Log.d(tag,
                    "Writing to characteristic ${characteristic.characteristicUuid}: " +
                            data.decodeToString()
                )
                peripheral?.write(characteristic, data, writeType = WriteType.WithResponse)
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun read(characteristic: Characteristic): ByteArray? {
        if (_state.value !is BleConnectionState.Connected) {
            Log.d(tag, "Cannot read: Not connected")
            return null
        }
        Log.d(tag, "Reading from characteristic ${characteristic.characteristicUuid}...")
        return peripheral?.read(characteristic)
    }

    @OptIn(ExperimentalUuidApi::class)
    fun observe(characteristic: Characteristic): Flow<ByteArray> {
        if (_state.value !is BleConnectionState.Connected) {
            Log.d(tag, "Cannot observe: Not connected")
            return emptyFlow()
        }
        Log.d(tag, "Observing characteristic ${characteristic.characteristicUuid}...")
        return peripheral?.observe(characteristic) ?: emptyFlow()
    }
}