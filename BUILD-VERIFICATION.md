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

## Local verification — 31 December 2026 (Focus System & Focus City rebuild)

- Branch: `batch-3-islamic-focus` (work uncommitted on top of `855c12c`).
- Environment: same Termux/ARM64 setup, Gradle 8.9, Android SDK Platform 35, Build-Tools 35.0.0. `local.properties` points at `~/.muslim-build/android-sdk`; local aapt2 override `/data/user/0/ai.antigem/files/usr/bin/aapt2`.
- Command: `gradle --no-daemon --console=plain -Pandroid.aapt2FromMavenOverride=... :app:testDebugUnitTest :app:assembleDebug`
- Result: `:app:compileDebugKotlin` and `:app:assembleDebug` **succeeded**; `:app:testDebugUnitTest` failed on two assertions in the newly added `FocusRewardsTest` (test expectations, not production code: `addDays("2026-12-31", 1)` correctly returns `2027-01-01`, and three placed items were miscounted as two).
- After correcting those two test expectations (main sources untouched), `:app:testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 17s.
- Unit tests: **72 tests, 0 failures, 0 errors, 0 skipped** (`app/build/test-results/testDebugUnitTest/`): 50 pre-existing tests + 22 new tests in `com.muslim.app.focus.FocusRewardsTest`.
- APK: `app/build/outputs/apk/debug/app-debug.apk` (19,609,281 bytes, assembled 31 Dec 15:11; no main source file is newer than the APK).
- SHA-256: `4793a8fb2bc8b3be820d6a40f380498fc87a39686ca5d2a821e903ee84c887ba`. Signature verified with `apksigner verify --print-certs` (Android debug certificate, v2 signing).

### What the new unit tests cover

- Session rewards: focused-time base coins, completion bonus, Deep Focus +10 % bonus and extra points, streak increase / same-day / reset / cap behaviour, partial sessions (≥ 5 focused minutes, reduced rate, no bonuses, no streak change), daily session-coin cap, determinism under repeated sessions.
- Progression: user level thresholds and progress, city XP thresholds, stage thresholds (1@L1 … 5@L8), city XP from placed items with multi-level items and +50 % road-adjacency bonus, adjacent-road detection.
- City rules: upgrade costs (rounded to 5, growing, max-level guard), placement bounds/occupancy/own-tile move, 8×8 grid and 48-placed-item cap, catalog well-formedness (39 items, unique ids and artwork, 7 non-empty categories), unlock reasons (stage, user level, focus minutes, ownership limit) in both languages.
- Economy balance: the cheapest item is affordable after one session, and a `small_house` is affordable within the first day of three 25-minute sessions while a single session is not enough.
- Date helpers: day-key arithmetic across a year boundary, `lastDayKeys`, `isNextDay`, epoch-day parsing.

### Not verified at runtime (Focus System rebuild)

- No Android device or emulator was available, so the following were **not exercised on a device** and are covered only by compilation and pure-logic unit tests:
  - Compose UI rendering of the new Focus hub, setup screen, animated session ring, celebration/confetti, city canvas (isometric art, ambient animation, tap hit-testing), shop/storage sheets, stats charts, settings sheet, onboarding; Arabic RTL and dark/light visual appearance.
  - `FocusSessionEngine` runtime behaviour on a device: AlarmManager delivery in Doze, auto-start of breaks, pause/resume, process-kill and reboot recovery, notification delivery.
  - Deep Focus `AccessibilityService`: enabling the service (including Android 13+ "restricted settings" for sideloaded apps), overlay display via `TYPE_ACCESSIBILITY_OVERLAY`, `GLOBAL_ACTION_HOME` bounce, allowed-app exemptions, and blocked-app counts. The verification logic (`connected && enabled`) is implemented but its real-world behaviour is untested.
  - Room `4 → 5` migration against an existing on-device database (the SQL was reviewed against the entity definitions only).
  - WorkManager reminder/daily-summary scheduling (`FocusReminderWorker`) and quiet-hours interaction through `NotificationCenter`.
  - Real-device performance of the city Canvas on low/mid-range hardware.

## Local verification — 2 January 2027 (Focus overhaul completion & bug fixes)

- Branch: `batch-3-islamic-focus`, on top of `855c12c`.
- Environment: same Termux/ARM64 setup, Gradle 8.9, Android SDK Platform 35, Build-Tools 35.0.0, local aapt2 override `/data/user/0/ai.antigem/files/usr/bin/aapt2`.
- Command: `gradle --no-daemon --console=plain -Pandroid.aapt2FromMavenOverride=... :app:testDebugUnitTest :app:assembleDebug`
- Result: **BUILD SUCCESSFUL** in 3m 53s (`:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:assembleDebug`).
- Unit tests: **75 tests, 0 failures, 0 errors, 0 skipped** (`com.muslim.app.focus.FocusRewardsTest`: 25 tests; 50 pre-existing tests).
- APK: `app/build/outputs/apk/debug/app-debug.apk` (20,132,455 bytes, assembled 2 Jan 09:26).
- SHA-256: `6d410e50007bf37099bbe6c37f10a428e911fbc0b1244ce198637c4fb228e772`. `apksigner verify` confirms v1 and v2 signatures (Android debug certificate). Manifest dump confirms `com.muslim.app.focus.FocusGuardService` is registered with `BIND_ACCESSIBILITY_SERVICE`.

### Fixes and additions in this run

- **Unlock gate bug**: `CityUnlocks.lockReason` compared raw `cityLevel` with the stage index; it now compares the current stage (derived from `CityCatalog.stageForCityLevel`) with the item's stage, matching the level named in the lock message. Tests added for stage 3 (level 4) and stage 5 (level 8).
- **Direct focus → city growth**: city XP now includes 1 XP per 3 focused minutes (`focusCityXp`), on top of placed-item XP and road-adjacency bonus, and is computed from lifetime SQL totals (`FocusLifetimeTotals`) so it keeps growing after the 120-session display limit. Stats/achievements totals and average/longest session also use lifetime totals. Displayed in the City HUD breakdown (`Buildings + roads + focus XP`).
- **Reward history UI**: Stats now shows the persisted reward ledger (sessions and achievements with coins/points, newest first) from `focus_reward_events` via `observeRewardEvents`.
- **Session completion edge cases**: ending exactly at the planned time is treated as a full completion (never lower-paid partial); completion notification uses the original session's language/task even after state is cleared or replaced by a break; stale celebration state is cleared when dismissed elsewhere.
- **Shop redesign**: `FocusShopSheet.kt` rewritten as a 2-column premium product-card grid fed by the same isometric renderer as the city (108 dp renders, category chips, premium badge, ownership cap, unlock/lock reasons, need-more-coins state, full-city notice, one-tap buy then placement mode).
- **Icon consistency**: focus UI/screens now use the Outlined icon set exclusively (including coin/star, playback and close icons).
- **Direct city progress in celebration**: celebration and city XP now include focus growth; zero-coin sessions state that no extra coins were added (never a fake reward animation).

### Still not verified at runtime

Same device-only limitations as the 31 December entry (Compose rendering on device, AlarmManager/Doze, accessibility blocking flow, Room 4→5 migration on a real database, WorkManager reminders, performance). In addition, Room DAO queries and the `4→5` migration are compile-checked only; no instrumented/Robolectric database test exists. The user-supplied reference images for the visual overhaul were not found on disk, so the visual direction follows the written brief.

## CI verification

- Workflow: `.github/workflows/android.yml` (Android build and tests), PR #3 (`batch-3-islamic-focus` → `phase-2-productivity`).
- Commit `437dec1f55b268310f3f4ae91957b2b9315110bc`: workflow run [52784031012](https://github.com/yousifmostafa350-arch/MUSLIM/actions/runs/52784031012) — **success** (Build debug APK ✓, Run unit tests ✓, artifact `muslim-debug-apk` uploaded, 18,179,699 bytes).
- Commit `855c12ce0395de7f78b7d6ff2907184a00b1dbf0`: workflow run [52784826437](https://github.com/yousifmostafa350-arch/MUSLIM/actions/runs/52784826437) — **success**.
- Commit `1b7f385285ed6c5f55eb65578af43337d70abb1f`: workflow run [53266266317](https://github.com/yousifmostafa350-arch/MUSLIM/actions/runs/53266266317) — **failure**: `:app:compileDebugKotlin` ran out of heap (`OutOfMemoryError`, Kotlin daemon 512 MB from the local-safe `gradle.properties`). Fixed in `cce9fbd` by passing `-Dorg.gradle.jvmargs="-Xmx2048m ..."` and `-Pkotlin.daemon.jvmargs=-Xmx2048m` in the CI workflow only (local defaults unchanged for ARM64/Termux builds).
- Commit `cce9fbd4317d1f7752edc04426be75d669d59156`: workflow run [53268233544](https://github.com/yousifmostafa350-arch/MUSLIM/actions/runs/53268233544) — **success** (Build debug APK ✓ in 4m 08s, Run unit tests ✓ in 31s, artifact `muslim-debug-apk` uploaded, 18,839,605 bytes).

## Not verified locally

- No Android device or emulator was available in the local environment. Installation, runtime UI, notifications, AlarmManager/WorkManager scheduling, boot/time-zone rescheduling, share-sheet import, Android Keystore encryption and cloud AI network calls have not been exercised on a device here.
- Cloud AI was not tested against an external provider because no API key was supplied.
