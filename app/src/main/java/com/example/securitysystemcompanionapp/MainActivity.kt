package com.example.securitysystemcompanionapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.compose.rememberNavController
import com.example.securitysystemcompanionapp.core.utils.PermissionHelper
import com.example.securitysystemcompanionapp.feature.navigation.AppNavGraph
import com.example.securitysystemcompanionapp.ui.theme.SecuritySystemCompanionAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Log.d("MainActivity", "All BLE permissions granted")
        } else {
            Log.w("MainActivity", "Some BLE permissions denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Request BLE permissions if needed
        val missingPermissions = PermissionHelper.getMissingBlePermissions(this)
        if (missingPermissions.isNotEmpty()) {
            Log.d("MainActivity", "Requesting permissions: ${missingPermissions.joinToString()}")
            requestPermissionLauncher.launch(missingPermissions)
        }

        setContent {
            SecuritySystemCompanionAppTheme {
                val navController = rememberNavController()
                AppNavGraph(navController)
            }
        }
    }
}
