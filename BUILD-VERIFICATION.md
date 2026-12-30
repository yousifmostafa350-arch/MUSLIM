# Build verification

GitHub Actions is configured to use JDK 17 and Gradle 8.9 with Android Gradle Plugin 8.7.3. The build job creates a debug APK and runs JVM unit tests. Check the latest Android build and tests workflow run for the authoritative CI result.

## Local verification — 30 December 2026

- Branch: `batch-3-islamic-focus`
- Environment: Termux on ARM64 Android, OpenJDK 21, Gradle 8.9, Android SDK Platform 35, Build-Tools 35.0.0.
- Local ARM64 note: AGP's default `aapt2` Maven artifact is x86-64 and cannot execute on this device, so the local run passed `-Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2"` using the Termux `aapt2` package (2.20-android-16.0.0_r4). This override is local only and is not committed; CI does not need it.
- Command: `gradle --no-daemon --console=plain -Pandroid.aapt2FromMavenOverride=... :app:testDebugUnitTest :app:assembleDebug`
- Result: **BUILD SUCCESSFUL**
- Unit tests: **50 tests, 0 failures, 0 errors, 0 skipped** (`app/build/test-results/testDebugUnitTest/`).
- APK: `app/build/outputs/apk/debug/app-debug.apk` (18,725,384 bytes), signature verified with `apksigner verify` (Android debug certificate, v2 signing).
- SHA-256: `7d481bd9087c2262415f281dd1b4f0bcf0b36dc9f67e58c0118eeec54a0fcd05`

## CI verification

- Workflow: `.github/workflows/android.yml` (Android build and tests), PR #3 (`batch-3-islamic-focus` → `phase-2-productivity`).
- Commit `437dec1f55b268310f3f4ae91957b2b9315110bc`: workflow run [52784031012](https://github.com/yousifmostafa350-arch/MUSLIM/actions/runs/52784031012) — **success** (Build debug APK ✓, Run unit tests ✓, artifact `muslim-debug-apk` uploaded, 18,179,699 bytes).

## Not verified locally

- No Android device or emulator was available in the local environment. Installation, runtime UI, notifications, AlarmManager/WorkManager scheduling, boot/time-zone rescheduling, share-sheet import, Android Keystore encryption and cloud AI network calls have not been exercised on a device here.
- Cloud AI was not tested against an external provider because no API key was supplied.
