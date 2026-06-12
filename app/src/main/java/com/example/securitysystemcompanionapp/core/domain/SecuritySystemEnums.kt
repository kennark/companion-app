package com.example.securitysystemcompanionapp.core.domain


enum class SecurityState(val displayName: String) {
    DISARMED("Disarmed"),           // System off, no monitoring
    ARMING("Arming"),             // Grace period before armed
    ARMED("Armed"),              // Monitoring active, motor disabled
    ALARM_TRIGGERED("Alarm Triggered"),    // Full alarm active
    ERROR("Error");               // System error state

    companion object {
        fun fromInt(id: Int): SecurityState {
            return entries[id]
        }
    }
}


enum class SecuritySystemCommandType(val id: Int, val displayName: String) {
    ARM(0, "Arm System"),
    DISARM(1, "Disarm System"),
    TRIGGER_ALARM(2, "Trigger Alarm"),
    STOP_ALARM(3, "Stop Alarm"),
    REBOOT(4, "Reboot System");
}