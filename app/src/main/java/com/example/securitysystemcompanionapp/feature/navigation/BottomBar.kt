package com.example.securitysystemcompanionapp.feature.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Bottom navigation bar with tabs for different screens
 */
@Composable
fun BottomBar(
    destinations: List<NavDestinations>,
    currentRoute: String?,
    onNavigate: (NavDestinations) -> Unit,
) {
    NavigationBar {
        destinations.forEach { destination ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label) },
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination) }
            )
        }
    }
}