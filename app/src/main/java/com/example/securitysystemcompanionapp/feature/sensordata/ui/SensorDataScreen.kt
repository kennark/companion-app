package com.example.securitysystemcompanionapp.feature.sensordata.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeviceUnknown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemCommandType
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemStatus
import com.example.securitysystemcompanionapp.core.utils.toRelativeTime
import com.example.securitysystemcompanionapp.core.domain.BleConnectionState

/**
 * Screen for displaying sensor data
 */
@Composable
fun SensorDataScreen(
    viewModel: SensorDataViewModel = hiltViewModel<SensorDataViewModel>(),
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val sendCommand = viewModel::sendCommand
    val refreshCurrentStatus = viewModel::refreshCurrentStatus


    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.subscribeToStatusUpdates()
                Lifecycle.Event.ON_STOP -> viewModel.unsubscribeFromStatusUpdates()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshCurrentStatus()
    }

    MainContent(status, connectionState, sendCommand, refreshCurrentStatus)
}

@Composable
private fun MainContent(
    status: SecuritySystemStatus?,
    connectionState: BleConnectionState?,
    sendCommand: (SecuritySystemCommandType) -> Unit,
    refreshCurrentStatus: () -> Unit
) {
    if (connectionState != BleConnectionState.Connected) {
        DeviceNotConnectedPanel()
    }
    else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SensorDataScreenContent(
                status = status,
                onSendCommand = { command ->
                    sendCommand(command)
                },
                onRefresh = {
                    refreshCurrentStatus()
                }
            )
        }
    }
}

@Composable
fun SensorDataScreenContent(
    status: SecuritySystemStatus?,
    onSendCommand: (SecuritySystemCommandType) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title and Refresh Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sensor Data",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onRefresh,
                modifier = Modifier.height(40.dp)
            ) {
                Text("Refresh")
            }
        }

        HorizontalDivider()

        if (status == null) {
            // Loading state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Status Cards
            StatusCard(
                title = "Security State",
                value = status.state.displayName,
            )

            StatusCard(
                title = "Alarm Trigger Count",
                value = status.alarmTriggerCount.toString(),
            )

            StatusCard(
                title = "Relay State",
                value = if (status.relayState) "On" else "Off",
            )

            StatusCard(
                title = "Battery",
                value = "${status.batteryPercentage}%",
                showProgressBar = true,
                progress = status.batteryPercentage / 100f
            )

            Text(
                text = "Last Updated: ${status.localTimeStamp.toRelativeTime()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            CommandButtonPanel(onSendCommand)
        }
    }
}

@Composable
private fun CommandButtonPanel(
    onSendCommand: (SecuritySystemCommandType) -> Unit
) {
    Text(
        text = "Send Command",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )

    CommandButton(
        onCommandSelected = onSendCommand
    )
}


@Composable
fun StatusCard(
    title: String,
    value: String,
    showProgressBar: Boolean = false,
    progress: Float = 0f
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showProgressBar) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                )
            }
        }
    }
}


@Composable
fun CommandButton(
    onCommandSelected: (SecuritySystemCommandType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedCommand by remember { mutableStateOf<SecuritySystemCommandType?>(null) }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(selectedCommand?.displayName ?: "Select a Command")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            SecuritySystemCommandType.entries.forEach { command ->
                DropdownMenuItem(
                    text = { Text(command.displayName) },
                    onClick = {
                        selectedCommand = command
                        onCommandSelected(command)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DeviceNotConnectedPanel() {
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
            Icon(
                imageVector = Icons.Default.DeviceUnknown,
                contentDescription = "Warning",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
            Text(
                text = "Device not connected",
            )

    }
}