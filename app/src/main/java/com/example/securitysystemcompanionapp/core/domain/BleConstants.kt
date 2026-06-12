package com.example.securitysystemcompanionapp.core.domain

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * BLE service and characteristic UUIDs for ESP32 communication
 */
@OptIn(ExperimentalUuidApi::class)
object BleConstants {
    // Standard UUIDs (customize these based on your ESP32 implementation)
    val GENERIC_ACCESS_SERVICE: Uuid = Uuid.parse("00001800-0000-1000-8000-00805f9b34fb")

    // Custom ESP32 service (update with your actual UUIDs)
    val SECURITY_SYSTEM_SERVICE: Uuid = Uuid.parse("4fafc201-1fb5-459e-8fcc-c5c9c331914b")

    // Characteristics (update with your actual UUIDs)
    val COMMAND_CHARACTERISTIC: Uuid = Uuid.parse("beb5483e-36e1-4688-b7f5-ea07361b26a8")

    val STATUS_CHARACTERISTIC: Uuid = Uuid.parse("beb5483e-36e1-4688-b7f5-ea07361b26a9")
}

