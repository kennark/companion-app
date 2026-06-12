package com.example.securitysystemcompanionapp.core.domain

data class SecuritySystemStatus(
    val state: SecurityState,
    val alarmTriggerCount: Int,
    val relayState: Boolean,
    val batteryPercentage: Int,
    val timestamp: Long,
    val localTimeStamp: Long = System.currentTimeMillis()
)