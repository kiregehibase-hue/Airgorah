# Airgorah Android

A separate Kotlin/Android application module for the Airgorah project.

## Current implementation

- Requests a standard Android Wi-Fi scan and listens for the system result broadcast; also supports reading the latest cached results.
- Displays SSID (or hidden-network label), advertised security capabilities, signal level in Android's 0–4 scale and dBm, frequency, and Wi-Fi band.
- Reports whether Wi-Fi is enabled and inventories attached USB devices by available manufacturer/product labels, vendor/product IDs, and interface classes.
- Shows Android/kernel versions and checks common `su` binary paths as a read-only diagnostic; this does not verify root access.
- Includes unit tests for the Wi-Fi security classifier.

This is a read-only defensive starter. It does not transmit packets, disconnect clients, create rogue access points, capture handshakes, collect credentials, or crack passwords.

## Security and privacy

- The Android app is a read-only observation starter; no active wireless testing is implemented.
- Android permissions are limited to Wi-Fi state, location permission required by supported Android scan APIs, and USB host feature detection.
- App backup is disabled.
- Never commit signing keys, API tokens, passwords, private certificates, local.properties, or unredacted capture files.
- Wi-Fi identifiers and capture files can reveal location and network details. Do not publish raw scan exports or captures without reviewing and redacting them.
- Only assess networks and devices you own or have explicit permission to test.

See the repository [SECURITY.md](../SECURITY.md) for vulnerability reporting.

Before release, complete the [Physical Device Acceptance Checklist](DEVICE_TEST_CHECKLIST.md) and follow the [release signing guide](RELEASE_SIGNING.md). CI release APKs are unsigned.

## Build\n
Open the `android/` folder in Android Studio, install Android SDK Platform 35 and a JDK 17, then run the `app` configuration.

Alternatively, with Gradle 8.9 installed:

```powershell
Set-Location .\android
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

The GitHub Actions workflow at `.github/workflows/android-validation.yml` runs the same build and unit-test tasks.

## Android limitations

Android controls Wi-Fi scanning and may throttle scan requests. The app can request a standard system scan, but Android may decline it or return cached results. Access may require runtime location permission and the device's location setting, depending on Android version and vendor behavior.

USB device detection and `su` path checks are informational only. They do not establish root access or prove that an external Wi-Fi adapter is supported. Monitor mode and packet injection require a compatible chipset, Android kernel/driver support, suitable permissions, and device-specific testing. Root alone does not guarantee support.

## Next development steps

1. Verify build and unit tests in GitHub Actions.
2. Add permission and scan-state UX for current Android versions.
3. Test on a physical phone and record OS/vendor behavior.
4. Research compatible external adapter/kernel combinations before implementing any adapter-specific integration.
5. Add passive capture/import and defensive analysis only after device compatibility and privacy review.


CI builds debug and unsigned release APKs and runs unit tests. The release APK must be signed by the owner before distribution.
