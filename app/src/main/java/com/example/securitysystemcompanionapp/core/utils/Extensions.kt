package com.example.securitysystemcompanionapp.core.utils

import com.example.securitysystemcompanionapp.core.domain.SecurityState
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemCommandType
import com.example.securitysystemcompanionapp.core.domain.SecuritySystemStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * Convert SecuritySystemCommand to byte array for transmission
 */
fun SecuritySystemCommandType.toByteArray(): ByteArray {
    return byteArrayOf(this.id.toByte())
}


fun ByteArray?.toSecuritySystemStatus(): SecuritySystemStatus? {

    this?.let {
        if (it.size < 6) return null

        return SecuritySystemStatus (
            state = SecurityState.fromInt(it[0].toInt() and 0xFF),
            alarmTriggerCount = it[1].toInt() and 0xFF,
            relayState = it[2].toInt() != 0,
            batteryPercentage = it[3].toInt() and 0xFF,
            timestamp = (((it[4].toInt() and 0xFF) shl 8) or
                    (it[5].toInt() and 0xFF))
                .toLong()
        )
    }
    return null
}

fun Long.toRelativeTime(): String {
    val diff = System.currentTimeMillis() - this  // assumes timestamp is in ms

    return when {
        diff < 2_000        -> "just now"
        diff < 60_000       -> "${diff / 1_000} seconds ago"
        diff < 3_600_000    -> "${diff / 60_000} minutes ago"
        diff < 86_400_000   -> "${diff / 3_600_000} hours ago"
        else                -> "${diff / 86_400_000} days ago"
    }
}

/**
 * Format timestamp as readable date string
 */
fun Long.toFormattedDate(): String {
    return SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(this))
}

/**
 * Format timestamp as time-only string
 */
fun Long.toFormattedTime(): String {
    return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(this))
}

/**
 * Format timestamp as time-ago string (e.g., "5 minutes ago")
 */
fun Long.toTimeAgo(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    return when {
        diff < 60_000 -> "just now"
        diff < 3_600_000 -> "${diff / 60_000} minute(s) ago"
        diff < 86_400_000 -> "${diff / 3_600_000} hour(s) ago"
        diff < 604_800_000 -> "${diff / 86_400_000} day(s) ago"
        else -> this.toFormattedDate()
    }
}

/**
 * Convert boolean to human-readable lock state
 */
fun Boolean.toLockState(): String {
    return if (this) "🔒 Locked" else "🔓 Unlocked"
}

/**
 * Safely convert ByteArray to String, handling encoding errors
 */
fun ByteArray?.toSafeString(): String {
    return this?.let {
        try {
            String(it, Charsets.UTF_8)
        } catch (e: Exception) {
            "Invalid data (${this.size} bytes)"
        }
    } ?: "No data"
}

/**
 * Null-safe list operations
 */
fun <T> List<T>?.getOrEmpty(): List<T> {
    return this ?: emptyList()
}

/**
 * Safe map access with default
 */
fun <K, V> Map<K, V>?.getOrEmpty(): Map<K, V> {
    return this ?: emptyMap()
}

/**
 * Truncate string with ellipsis if too long
 */
fun String.truncate(maxLength: Int = 50): String {
    return if (this.length > maxLength) {
        this.take(maxLength - 3) + "..."
    } else {
        this
    }
}

/**
 * Safely parse integer with fallback
 */
fun String?.toIntOrZero(): Int {
    return this?.toIntOrNull() ?: 0
}

/**
 * Safely parse float with fallback
 */
fun String?.toFloatOrZero(): Float {
    return this?.toFloatOrNull() ?: 0f
}

