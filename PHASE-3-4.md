# Phase 3–4 batch — focus and Islamic life

## Implemented
- Focus timer with 15, 25, 45 and 60 minute presets, start/pause/reset.
- Completed focus sessions persisted in Room v3.
- Islamic daily log persists the five prayer checkboxes, Quran pages, and morning/evening adhkar.
- Daily logs use a local date key.
- Offline prayer-time calculation for Egypt using the Egyptian General Authority of Survey convention (Fajr 19.5°, Isha 17.5°).
- Optional prayer reminders using Android AlarmManager, notification permission on Android 13+, and boot/time-change rescheduling. Reminders are inexact and can be delayed by Android.
- City selection for Suez, Cairo, Alexandria, Ismailia, Port Said, Aswan, Tanta and Mansoura; selected city saved in DataStore.
- Unit tests cover prayer-time ordering, expected Suez winter ranges, city differences and minute bounds.
- Arabic/English labels and RTL/LTR support.

## Verification status
- The original focus/Islamic screen batch passed the debug APK build and unit tests.
- The latest notification-enabled commit passed the debug APK build, unit tests, and artifact upload in GitHub Actions.
- No physical-device/emulator test has been performed.

## Progress dashboard batch
- Home dashboard now summarizes completed/open tasks, weekly habit check-ins against weekly targets, focus sessions and minutes, prayer check-ins for the current week, and Quran pages logged this week.
- Statistics are derived from Room-backed flows; no duplicate counters or manual totals are stored.
- Progress ratios are bounded between 0 and 100%, and empty targets safely show zero progress.
- Unit tests cover aggregation, ratios, empty data, and negative counter clamping.

## Remaining work
- Prayer reminders use inexact alarms, so Android may delay delivery; they are not adhan audio.
- Focus countdown does not continue or notify after the app process is stopped.
- Prayer times are currently provided for the listed Egyptian cities only. The device time zone is used; users travelling outside Egypt should not rely on these values.
- The prayer checklist remains a manual personal log.
