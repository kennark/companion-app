package com.example.securitysystemcompanionapp.feature.connection.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.securitysystemcompanionapp.core.domain.BleConnectionState
import com.juul.kable.Advertisement
import com.juul.kable.ExperimentalApi
import com.juul.kable.Peripheral

/**
 * Screen for device connection control
 */
@Composable
fun DeviceControlScreen(
    viewModel: DeviceScanViewModel = hiltViewModel<DeviceScanViewModel>(),
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val connectedDevice by viewModel.connectedDevice.collectAsStateWithLifecycle()
    val scannedDevices by viewModel.discoveredDevices.collectAsStateWithLifecycle()

    DeviceControlScreenContent(
        connectionState = connectionState,
        connectedDevice = connectedDevice,
        scannedDevices = scannedDevices,
        onConnectToDevice = viewModel::connectToDevice,
        onDisconnect = viewModel::disconnectFromDevice,
        onStartScan = viewModel::startScanning,
        onStopScan = viewModel::stopScanning,
    )
}

/**
 * Main content handler
 */
@Composable
private fun DeviceControlScreenContent(
    connectionState: BleConnectionState,
    connectedDevice: Peripheral?,
    scannedDevices: List<Advertisement>,
    onConnectToDevice: (Advertisement) -> Unit,
    onDisconnect: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit
) {
    Column {
        // Connection Status
        ConnectionStatusCard(connectionState, connectedDevice)

        if (connectionState == BleConnectionState.Connected)
            DisconnectButton(onDisconnect = onDisconnect)

        if (connectionState is BleConnectionState.Error) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Error: ${connectionState.errorMessage}",
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        if (connectionState !is BleConnectionState.Connected)
            ScanSection(
                connectionState,
                onStartScan,
                onStopScan,
                scannedDevices,
                onConnectToDevice
            )
    }
}

/**
 * Card for displaying connection status with icon and text
 */
@Composable
private fun ConnectionStatusCard(connectionState: BleConnectionState, device: Peripheral?) {
    val statusText = when (connectionState) {
        is BleConnectionState.Connected -> "Connected"
        is BleConnectionState.Connecting -> "Connecting..."
        is BleConnectionState.Disconnected -> "Disconnected"
        is BleConnectionState.Error -> "Error"
        is BleConnectionState.Scanning -> "Scanning"
        is BleConnectionState.Idle -> "Idle"
        is BleConnectionState.Scanned -> "Scan Complete"
    }

    val statusColor = when (connectionState) {
        is BleConnectionState.Connected -> Color.Green
        is BleConnectionState.Error -> Color.Red
        else -> Color.Gray
    }

    val statusIcon = when (connectionState) {
        is BleConnectionState.Connected -> Icons.Default.BluetoothConnected
        is BleConnectionState.Scanning -> Icons.Default.BluetoothAudio
        is BleConnectionState.Disconnected -> Icons.Default.BluetoothDisabled
        is BleConnectionState.Error -> Icons.Default.ErrorOutline
        else -> Icons.Default.Bluetooth
    }

    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (connectionState !is BleConnectionState.Connecting) Icon(
                imageVector = statusIcon,
                contentDescription = "Status",
                tint = statusColor
            ) else CircularProgressIndicator(color = statusColor, modifier = Modifier.size(24.dp))
            Text(text = statusText)
        }
        if (connectionState is BleConnectionState.Connected && device != null) {
            ConnectedDeviceInfoText(device)
        }
    }
}

@Composable
private fun ScanSection(
    connectionState: BleConnectionState,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    scannedDevices: List<Advertisement>,
    onConnectToDevice: (Advertisement) -> Unit
) {

    ScanButton(connectionState, onStartScan, onStopScan)

    DeviceList(scannedDevices, onConnectToDevice)
}

@Composable
private fun DisconnectButton(
    onDisconnect: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Button(
            onClick = onDisconnect,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
        ) {
            Text("Disconnect")
        }
    }
}
@Composable
private fun ScanButton(
    connectionState: BleConnectionState,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit
) {
    Row {
        Button(
            onClick = if (connectionState == BleConnectionState.Scanning) onStopScan else onStartScan,
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
        ) {
            Text(if (connectionState == BleConnectionState.Scanning) "Stop Scan" else "Start Scan")
        }
    }
}

@Composable
private fun DeviceList(
    devices: List<Advertisement>,
    onDeviceSelected: (Advertisement) -> Unit
) {
    LazyColumn {
        items(devices) { device ->
            DeviceInfoCard(device, onClick = { onDeviceSelected(device)})
        }
    }
}

@OptIn(ExperimentalApi::class)
@Composable
private fun DeviceInfoCard(
    device: Advertisement,
    onClick: () -> Unit
) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
        onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Device: ${device.name}")
            Text(text = "MAC: ${device.identifier}")
        }
    }
}

@OptIn(ExperimentalApi::class)
@Composable
private fun ConnectedDeviceInfoText(device: Peripheral?) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Device: ${device?.name}")
        Text(text = "MAC: ${device?.identifier}")
    }
}