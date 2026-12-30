# Phase 3–4 batch — Islamic life and focus

## Delivered in this batch
- Replaced the Focus placeholder with a functional in-app focus timer.
- Presets: 15, 25, 45 and 60 minutes.
- Start, pause and reset controls; completion count for the current screen session.
- Replaced the Islamic Life placeholder with a daily manual tracker for the five prayers, Quran pages, and morning/evening adhkar counters.
- Arabic and English labels and RTL/LTR support through the existing app layout.

## Important limitations
- Focus session count and Islamic tracker values are currently session-state only. They are not yet durable across process death or app restart.
- No background timer notification, sound, app blocking, prayer-time calculation, adhan alert, or location permission has been implemented.
- Prayer completion is a manual personal log, not an assertion of prayer times or religious rulings.
- Do not mark this batch fully complete until CI succeeds and the screens are exercised on an Android device or emulator.

## Next batch
- Persist Islamic daily logs and focus-session history with Room/DataStore and migrations.
- Add an explicit daily date key and history browsing.
- Implement accurate prayer-time calculation with a selectable calculation method and location/manual city settings, then add tested notifications and permission handling.
- Add focus-session notification/foreground-service behavior and app blocking only after Android background restrictions are handled.


Persistence update: Islamic daily logs and completed focus-session counts are stored in Room v3; the active countdown itself remains session state.
