package com.example.securitysystemcompanionapp.feature.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector


enum class NavDestinations(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    SCAN(
        route = "scan",
        label = "Scan",
        icon = Icons.Default.Bluetooth
    ),
    DEVICE(
        route = "device",
        label = "Device",
        icon = Icons.Default.Devices
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
        icon = Icons.Default.Settings
    )
}