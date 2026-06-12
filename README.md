Companion application for [Security system](https://github.com/kennark/securitysystem)


## Key Features

1. Scanning & Connection

2. Device Control
   - Arm/Disarm alarm system
   - Get real-time device status
   - Send commands


## Architecture

### Technology Stack
- **Kotlin** with Coroutines for async operations
- **Jetpack Compose** for modern declarative UI
- **KaBLE** for BLE communication
- ...

### Layers

1. **UI Layer** - Composable screens with state management
2. **ViewModel Layer** - State holder
3. **Repository Layer** - Data access abstraction
4. **Device Layer** - Device functions handler
5. **BLE Layer** - KaBLE library integration

## Future Enhancements

1. **Background Service** - Foreground service for persistent BLE connection
2. **Log Persistence** - Database logging for sensor data history
3. **Notifications** - Push alerts for device events
4. **Settings Screen** - App configuration and device preferences
5. **Multi-Device Support** - Connect to multiple ESP32s simultaneously

