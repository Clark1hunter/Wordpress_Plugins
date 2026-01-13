# Demumu - Android Safety Companion App

An Android application that mimics the iOS Demumu app (also known as "Are You Dead?"), providing a safety check-in system for people who live alone.

## Features

### Core Functionality
- **Daily Check-In System**: Large, easy-to-tap button for daily check-ins
- **Emergency Contact Alerts**: Automatically notifies your emergency contact if you miss check-ins
- **Privacy-Focused**:
  - Encrypted local storage using Android EncryptedSharedPreferences
  - No location tracking
  - No account or login required
  - All data stored locally on device

### Alert System
- Miss 1 day: Reminder notification
- Miss 2 days: Warning notification
- Miss 3 days: Emergency contact is notified via email

### User Interface
- Clean, minimalist design
- Simple setup process (just add an emergency contact email)
- Check-in streak tracking
- Settings screen to manage emergency contact
- Visual feedback for successful check-ins

## Technical Details

### Built With
- **Language**: Kotlin
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture Components**:
  - WorkManager for background monitoring
  - EncryptedSharedPreferences for secure data storage
  - AndroidX libraries
  - Material Design components

### Key Dependencies
- AndroidX Core & AppCompat
- WorkManager for periodic check-in monitoring
- Security Crypto for encrypted preferences
- Kotlin Coroutines for async operations
- JavaMail API for email notifications

### Project Structure
```
DemumulAndroid/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/demumu/android/
│   │       │   ├── DemumulApplication.kt
│   │       │   ├── MainActivity.kt
│   │       │   ├── SetupActivity.kt
│   │       │   ├── SettingsActivity.kt
│   │       │   ├── PreferencesManager.kt
│   │       │   ├── CheckInWorker.kt
│   │       │   └── NotificationHelper.kt
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   ├── drawable/
│   │       │   ├── values/
│   │       │   └── menu/
│   │       └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Building the App

### Prerequisites
- Android Studio (latest version recommended)
- JDK 17 or higher
- Android SDK with API level 34

### Build Instructions

1. **Open in Android Studio**:
   ```bash
   # Open Android Studio and select "Open an existing project"
   # Navigate to the DemumulAndroid folder
   ```

2. **Sync Gradle**:
   - Android Studio should automatically sync Gradle dependencies
   - If not, click "Sync Project with Gradle Files" in the toolbar

3. **Build the APK**:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be generated at: `app/build/outputs/apk/debug/app-debug.apk`

4. **Build Release APK**:
   ```bash
   ./gradlew assembleRelease
   ```

### Running on Device/Emulator

1. Connect an Android device or start an emulator
2. Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

## Usage

### First Time Setup
1. Launch the app
2. Enter an emergency contact email address
3. Tap "Continue"

### Daily Use
1. Open the app
2. Tap the large "CHECK IN" button once per day
3. You'll see a confirmation message

### Changing Emergency Contact
1. Tap the menu icon (three dots) in the top right
2. Select "Settings"
3. Update the email address
4. Tap "Save Changes"

## Privacy & Security

- **No Network Tracking**: The app doesn't track your location or send any telemetry
- **Encrypted Storage**: All check-in data and contact information is encrypted using Android's Security library
- **Local-Only Data**: All information stays on your device
- **No Account Required**: No registration, login, or cloud services

## Important Notes

### Email Functionality
The current implementation includes placeholder code for email notifications. In a production environment, you should:

1. **Use an Email Service API** (recommended):
   - SendGrid
   - Mailgun
   - Amazon SES
   - Firebase Cloud Functions with Nodemailer

2. **Set up a backend server** to handle email sending securely without exposing credentials in the app

### Permissions
The app requires the following permissions:
- `INTERNET`: For sending email notifications
- `POST_NOTIFICATIONS`: For showing local notifications
- `SCHEDULE_EXACT_ALARM`: For precise check-in monitoring

## Future Enhancements

Potential features for future versions:
- Multiple emergency contacts
- Customizable check-in frequency
- Check-in history view
- Custom notification sounds
- Widget for quick check-ins
- Biometric authentication option
- Export check-in data

## License

This is a demonstration project inspired by the iOS Demumu app.

## Comparison with iOS Version

| Feature | iOS Demumu | This Android Version |
|---------|-----------|---------------------|
| Daily Check-in | ✓ | ✓ |
| Emergency Contact Alert | ✓ | ✓ |
| Encrypted Storage | ✓ | ✓ |
| No Location Tracking | ✓ | ✓ |
| No Account Required | ✓ | ✓ |
| Background Monitoring | ✓ | ✓ |
| Price | $0.99 | Free (Open Source) |

## Contributing

Feel free to submit issues, fork the repository, and create pull requests for any improvements.

## Acknowledgments

- Inspired by the iOS Demumu app (https://apps.apple.com/us/app/demumu/id6745099872)
- Created to provide a similar safety tool for Android users

---

**Disclaimer**: This app is designed to supplement, not replace, proper emergency services and support networks. Always have multiple ways to stay connected with loved ones.
