# Airgorah Android

A separate Kotlin/Android application module for the Airgorah project.

## Current implementation

- Reads Wi-Fi scan results already made available by Android.
- Displays SSID (or hidden-network label), advertised security capabilities, signal level, and frequency.
- Reports whether Wi-Fi is enabled and whether USB devices are attached.
- Includes unit tests for the Wi-Fi security classifier.

This is a read-only defensive starter. It does not transmit packets, disconnect clients, create rogue access points, capture handshakes, collect credentials, or crack passwords.

## Build

Open the `android/` folder in Android Studio, install Android SDK Platform 35 and a JDK 17, then run the `app` configuration.

Alternatively, with Gradle 8.9 installed:

```powershell
Set-Location .\android
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

The GitHub Actions workflow at `.github/workflows/android-validation.yml` runs the same build and unit-test tasks.

## Android limitations

Android controls Wi-Fi scanning and may throttle scan requests. This app reads the latest results Android exposes; it does not force a fresh radio scan. Access may require runtime location permission and the device's location setting, depending on Android version and vendor behavior.

USB device detection is informational only. It does not establish that an external Wi-Fi adapter is supported. Monitor mode and packet injection require a compatible chipset, Android kernel/driver support, suitable permissions, and device-specific testing. Root alone does not guarantee support.

## Next development steps

1. Verify build and unit tests in GitHub Actions.
2. Add permission and scan-state UX for current Android versions.
3. Test on a physical phone and record OS/vendor behavior.
4. Research compatible external adapter/kernel combinations before implementing any adapter-specific integration.
5. Add passive capture/import and defensive analysis only after device compatibility and privacy review.
