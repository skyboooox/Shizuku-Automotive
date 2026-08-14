# Shizuku on Android Automotive

This branch adds startup support for Android Automotive OS devices that use a
headless system user. On these systems, user 0 runs in the background while the
vehicle UI and Shizuku Manager run as a foreground secondary user.

The changes are intentionally limited to devices that report Android's
`FEATURE_AUTOMOTIVE` feature. Normal Android phone and tablet multi-user behavior
remains unchanged.

## What changes

- Shows ADB startup controls to the visible Automotive user.
- Enables the boot receiver in the manifest.
- Starts only from the foreground Automotive user, avoiding duplicate attempts
  from the headless or other background users.
- Allows authenticated manual starts and watchdog recovery from that foreground
  secondary user.
- Defaults a fresh installation to ADB startup, boot startup, and watchdog
  recovery.

## Device requirements

The APK change alone cannot make ADB survive a reboot. The device still needs:

- an ADB transport available after boot, such as a persistent TCP ADB port;
- the Manager's ADB key authorized for the foreground user;
- `android.permission.WRITE_SECURE_SETTINGS` granted to the Manager;
- battery/background restrictions disabled as required by the system image; and
- any OEM-provided auto-start permission or allowlist enabled.

Keep network ADB restricted to a trusted network. A persistent TCP ADB endpoint
increases the attack surface of the device.

## Validation

The branch has been validated on an Android 14 Automotive headless-system-user
device with Shizuku Manager running in the foreground secondary user. The test
covered boot startup, server recovery after termination, and watchdog restart.

This is a device-tested integration branch based on
`v13.6.0.r1318-thedjchi`; it is not an official Shizuku release.
