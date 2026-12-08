# focus-and-alarm

## Scope and target platforms
- Android enforcement app intended for Pixel 9a (Android 14+) with on-device scheduling and alarm logic.
- macOS companion app for Monterey and later, built in SwiftUI.
- Default target: universal binary for Intel + Apple Silicon (can be narrowed later if needed).

## Android capabilities (core)
- App blocking uses ADB-enabled provisioning; preferred enforcement is Device Owner with DevicePolicyManager to suspend or hide selected packages.
- Scheduled re-blocking runs fully offline using local schedules and reasserts on boot and after device time changes.
- Alarm: exact scheduling with full-screen alarm UI, max volume escalation, continuous vibration pattern, and persistent foreground audio until dismissal.
- Dismissal requires both ADB connection and scanning two QR/barcodes.
- Ensure that force closing the app and archiving doesn't work. Allow powering off the phone (as the next point will occur)
- Reboot buffer: if the alarm was not dismissed and the phone was switched off, after device startup, a 10‑minute grace period runs before the alarm restarts at max volume with vibration.

## macOS companion capabilities (core)
- Configure blocked apps list by reading installed Android packages and displaying human-readable labels.
- Configure daily time windows for blocking and alarm schedules.
- “Emergency unlock” flow requires physical USB connection, successful ADB handshake, and presenting two QR/barcodes to scan on Android.
- QR/barcode training is initiated from macOS; the Train button opens the Android scanner to learn two codes.
- Syncs configuration to device and can read back device state for conflict resolution.

## Enforcement mechanism choice
- Primary: Device Owner provisioning via ADB to enable reliable, non-bypassable app suspension.
- Fallback (if Device Owner is not possible): Usage Access + Accessibility overlay blocking with reduced guarantees.
- The Android app should expose a clear status indicator showing which mode is active and any missing privileges.

## Data model and sync flow
- Canonical configuration lives on macOS and is mirrored on Android.
- Config fields include:
  - blockedPackages (package identifiers)
  - schedules (timezone-aware time windows)
  - alarm (wake time, ringtone, volume policy, vibration pattern)
  - unlockWindow (optional temporary disable duration)
  - qrTokens (two tokens or hashes required to dismiss)
  - lastUpdatedAt (ISO timestamp for conflict handling)
- Sync over USB using ADB file transfer into app storage, followed by an explicit import trigger; Android persists in encrypted storage.
- Conflict strategy: last-write-wins with device state surfaced in macOS UI.

## UI/UX (Tailwind-like aesthetic)
- Use a compact design system with consistent spacing scale (4/8/12/16/24), rounded corners, and high-contrast typography.
- Android: Material 3 with custom color tokens, strong shadows, and card-based settings layout.
- macOS: SwiftUI using a single column “settings” layout with pill-style toggles and section headers.

## Security and safety constraints
- No network dependency for blocking or alarm behavior.
- Emergency unlock requires physical USB connection and dual QR/barcode scan to increase friction.
- Persist blocking state across reboots and time changes; always reassert after boot.
- Alarm uses foreground service, wake lock, and audio focus to avoid OS silencing; always vibrate.

## Build, test, and deployment
- Android: build with Gradle (assembleDebug / assembleRelease) and run local unit tests; use minimum SDK suitable for modern alarm/vibration APIs.
- macOS: build with Xcode on Monterey+; target “Any Mac” for universal binary.
- Onboarding requires installing Android platform-tools (ADB), enabling USB debugging, and Device Owner provisioning when possible.

## Current scaffold status
- ✅ Monorepo folders created:
  - `/home/runner/work/focus-and-alarm/focus-and-alarm/android-app`
  - `/home/runner/work/focus-and-alarm/focus-and-alarm/mac-companion`
  - `/home/runner/work/focus-and-alarm/focus-and-alarm/shared-spec`
- ✅ Shared config schema + sample include:
  - phase-1 app blocking fields
  - smart-light pre-alarm defaults (6500K, 100% brightness, T-15m)
  - alarm volume ramp policy fixed to 30 seconds
- ✅ Android scaffold includes:
  - alarm scheduling receiver/service skeleton
  - 30-second low→max volume ramp implementation in `AlarmForegroundService`
  - blocking mode evaluation skeleton (Device Owner + fallback)
  - boot/time-change receiver skeleton and dismissal validator
- ✅ macOS scaffold includes:
  - Swift package target for companion logic
  - config, ADB, sync, unlock, and light automation service skeletons

## Local validation commands (scaffold)
- macOS companion build:
  - `cd /home/runner/work/focus-and-alarm/focus-and-alarm/mac-companion && swift build`
- Android scaffold checks (requires Android SDK setup):
  - `cd /home/runner/work/focus-and-alarm/focus-and-alarm/android-app && ./gradlew tasks`
  - `cd /home/runner/work/focus-and-alarm/focus-and-alarm/android-app && ./gradlew assembleDebug`

## Current source layout

This repository keeps the Android app and shared configuration described above. The macOS companion includes both the earlier Swift package under `mac-companion/Sources/` and the newer Xcode project under `mac-companion/Focus Companion/`. Open the Xcode project in Xcode to build the newer companion. The Xcode user settings and local backup files are excluded by `.gitignore`.

## Authors

_This was primarily programmed by AI. System architecture designed by Shravan Sundar._
