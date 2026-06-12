package com.example.securitysystemcompanionapp.feature.navigation


import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import com.example.securitysystemcompanionapp.feature.connection.ui.DeviceControlScreen
import com.example.securitysystemcompanionapp.feature.settings.ui.SettingsScreen
import com.example.securitysystemcompanionapp.feature.sensordata.ui.SensorDataScreen

/**
 * Main navigation graph composable
 * Handles routing between screens and state management
 */
@Composable
fun AppNavGraph(navController: NavHostController) {

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val bottomNavDestinations = remember { NavDestinations.entries }
    val showBottomBar = bottomNavDestinations.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(
                    destinations = bottomNavDestinations,
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            // Pop up to start destination to avoid building up a huge back stack
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true  // avoid duplicate destinations
                            restoreState = true     // restore state when reselecting
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestinations.SCAN.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestinations.SCAN.route) {
                DeviceControlScreen()
            }

            composable(NavDestinations.DEVICE.route) {
                SensorDataScreen()
            }

            composable(NavDestinations.SETTINGS.route) {
                SettingsScreen()
            }
        }
    }
}