# AutoTrack

**AutoTrack** is a native Android application designed to help car owners easily track vehicle maintenance, fuel logs, service reminders, and overall vehicle health in one place.

---

## Features

- **Garage & Vehicle Management**: Store multiple vehicles with details like make, model, year, license plate, current mileage, fuel type, power, and VIN.
- **Fuel Tracking**: Log fill-ups with fuel quantity, cost, fuel type, and odometer readings. Auto-updates car mileage.
- **Maintenance Records**: Keep track of repairs, oil changes, and service history with detailed costs and dates.
- **Service Reminders**: Set upcoming service reminders based on due dates and mileage with automated local alarm notifications.
- **User Authentication**: Secure email and password sign-in/registration powered by Firebase Authentication.
- **Appearance Customization**: Switch easily between Light Mode, Dark Mode, and System Default theme.

---

## Tech Stack & Architecture

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 Design
- **Architecture Pattern**: MVVM (Model-View-ViewModel) with Kotlin Coroutines & `StateFlow`
- **Database & Storage**: [Room Database](https://developer.android.com/training/data-storage/room) & [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)
- **Backend Services**: [Firebase Authentication](https://firebase.google.com/docs/auth) & Analytics
- **Background Tasks**: `WorkManager` & `AlarmManager` for scheduled notifications
- **Image Loading**: [Coil Compose](https://coil-kt.github.io/coil/compose/)

---

## Testing

AutoTrack includes comprehensive automated tests covering unit logic and UI flows:

- **Unit Tests**: 76 passing unit tests covering all ViewModels and Repositories using JUnit 4, MockK, and `kotlinx-coroutines-test`.
- **UI Instrumented Tests**: Jetpack Compose UI and Espresso tests validating navigation tabs, login flows, and settings.

To run unit tests:
```bash
./gradlew testDebugUnitTest
```

To run instrumented UI tests (requires connected device/emulator):
```bash
./gradlew connectedDebugAndroidTest
```

---

## Getting Started

### Prerequisites
- **Android Studio** (2024.2+ recommended)
- **JDK**: 11 or higher
- **Min SDK**: 24 (Android 7.0) | **Target SDK**: 37

### Build & Run
1. Clone or open the project in Android Studio.
2. Ensure a `google-services.json` file is present in the `app/` directory (for Firebase setup).
3. Build and run the app on an emulator or physical device:
   ```bash
   ./gradlew installDebug
   ```

### Generate Release APK
To build the release APK:
```bash
./gradlew assembleRelease
```
The output APK will be placed in `apk/app-release.apk`.
