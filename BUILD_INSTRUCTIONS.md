# Build APK Instructions

### Method 1: Debug APK (for testing)
1. In Android Studio: **Build** -> **Build Bundle(s) / APK(s)** -> **Build APK(s)**
2. Wait for build completion
3. Click **locate** in the notification to find the APK file
4. Transfer APK to your phone and install

### Method 2: Release APK (for distribution)
1. In Android Studio: **Build** -> **Generate Signed Bundle / APK**
2. Select **APK**
3. Create or use existing keystore
4. Follow the wizard to generate signed APK

### APK Location
Debug APKs are typically found at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Manual Installation
1. Enable "Install from unknown sources" in phone settings
2. Transfer APK to phone (USB, Bluetooth, or cloud)
3. Tap the APK file to install
