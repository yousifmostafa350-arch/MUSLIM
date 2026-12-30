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

## New planner notification batch
- Task deadline reminders are now scheduled automatically for every incomplete task with a future due date.
- Editing a task deadline, completing a task, or deleting it causes the next planner state update to replace/cancel its scheduled reminder.
- Notifications use a dedicated task-reminder channel and show the task title plus its description when available.
- Task reminders are restored after device reboot, time change, and time-zone change from a saved task snapshot.
- Task reminders use Android inexact alarms and require the Android notification permission to be granted. Android may delay delivery.
- No reminder is scheduled for completed tasks or tasks without a future due date.

## Verification status
- The previous focus/Islamic batch passed the debug APK build and unit tests.
- The new task reminder batch has been submitted to CI; it must pass build/tests before it is considered verified.
- No physical-device/emulator test has been performed.

## Progress dashboard batch
- Home dashboard summarizes completed/open tasks, weekly habit check-ins against weekly targets, focus sessions and minutes, prayer check-ins for the current week, and Quran pages logged this week.
- Statistics are derived from Room-backed flows; no duplicate counters or manual totals are stored.
- Progress ratios are bounded between 0 and 100%, and empty targets safely show zero progress.
- Unit tests cover aggregation, ratios, empty data, and negative counter clamping.

## Remaining work
- Prayer and task reminders use inexact alarms, so Android may delay delivery; prayer reminders are not adhan audio.
- Focus countdown does not continue or notify after the app process is stopped.
- Task reminder delivery still needs physical-device testing, including notification permission and reboot behavior.
- Prayer times are currently provided for the listed Egyptian cities only. The device time zone is used; users travelling outside Egypt should not rely on these values.
- The prayer checklist remains a manual personal log.
