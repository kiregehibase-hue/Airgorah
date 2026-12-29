# Airgorah Android — Physical Device Acceptance Checklist

This checklist is required before calling the Android app deployment-ready. CI success does not prove Wi-Fi chipset or USB adapter compatibility.

## Install and permission handling
- [ ] Install the debug APK from the latest successful Android validation run.
- [ ] Confirm launch and relaunch on supported Android versions (API 26 or newer).
- [ ] Grant location permission and verify Wi-Fi results are displayed where the OS permits.
- [ ] Deny and later revoke permission; verify a clear explanation appears and the app does not crash.
- [ ] Test with Android's location setting disabled and document vendor-specific behavior.

## Wi-Fi observations
- [ ] Test with Wi-Fi enabled and disabled.
- [ ] Request a fresh scan and verify the scan-result broadcast updates the screen.
- [ ] Test Android scan throttling and confirm cached results are labelled accurately.
- [ ] Check hidden SSID, WPA2, WPA3, WEP, and open-network labels against a known test environment.
- [ ] Verify signal strength, dBm, frequency, and band display.
- [ ] Confirm the app only uses standard Android Wi-Fi scanning and does not transmit attack traffic.

## USB adapter diagnostics
- [ ] Connect and disconnect each available USB Wi-Fi adapter.
- [ ] Record manufacturer/product labels, VID:PID, interface count, and interface classes.
- [ ] Compare observations with the adapter vendor/chipset documentation.
- [ ] Do not infer monitor-mode, injection, or driver support from USB identifiers alone.
- [ ] Record phone model, Android build, kernel version, adapter chipset, and driver status for each test.

## Security and deployment blockers
- [ ] Confirm no active deauthentication, rogue access point, handshake capture, credential collection, or password cracking feature is present.
- [ ] Test only networks and devices owned by you or covered by explicit permission.
- [ ] Confirm scan identifiers are not exported or shared without a deliberate user action.
- [ ] Record device model, Android version, test date, and any failures before release.
- [ ] Rooted-phone and external-adapter support remains unverified until each specific phone/kernel/chipset combination is tested.
