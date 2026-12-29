# Airgorah Android release signing

CI builds and uploads an **unsigned release APK**. It is not ready for public distribution until the owner signs it with a private release key and tests the signed APK.

## Sign with Android Studio

1. Download the unsigned release APK from the latest successful **Android validation** workflow run.
2. Open the repository's `android` directory in Android Studio.
3. Select **Build → Generate Signed Bundle / APK → APK**.
4. Create or select your private release keystore.
5. Choose the release build variant and generate the signed APK.
6. Keep the keystore, passwords, and key alias private and backed up securely. Never commit them or send them in chat.
7. Install the signed APK on your device and complete the Airgorah physical-device checklist before distribution.

## Security requirements

- Do not reuse a debug key for public release.
- Do not put signing passwords in source code, Gradle files, README files, or shell history.
- Keep at least one secure backup of the release keystore. Losing it can prevent future updates under the same app identity.
- Verify the APK signature before sharing it.
- Test only networks and devices you own or are explicitly authorized to assess.

CI artifacts are temporary and retained for seven days; download and store any required build securely.
