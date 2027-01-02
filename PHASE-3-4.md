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

## Remaining work (earlier batches)
- Prayer and task reminders use inexact alarms, so Android may delay delivery; prayer reminders are not adhan audio.
- Task reminder delivery still needs physical-device testing, including notification permission and reboot behavior.
- The prayer checklist remains a manual personal log.

## Life OS batch (December 2026, branch `batch-3-islamic-focus`)

### Implemented in code (built and unit-tested locally)
- **Room v4**: adds subtasks, project milestones, Quran bookmarks, dhikr counts, notification/communication history, automation rules/logs, operator logs and assistant messages; extends tasks/projects/notes/events/habits/focus sessions. Explicit `MIGRATION_3_4` matches the generated v4 schema (no destructive fallback).
- **Navigation & theming**: bottom destinations Home / Planner / Focus / Assistant / More; More opens Islamic Life, Inbox, Communications, Automations, Phone Operator and Settings. Dark navy/blue/purple and light palettes, system theme option, Arabic default with RTL and English with LTR.
- **Planner expansion**: task subtasks, priority, category/tags, recurrence and archive; project due date, status, milestones and progress; note pinning, categories, project/task links; event recurrence, reminder minutes, upcoming-events list and conflict warnings; habit optional reminder time and weekly progress; validation messages localized in Arabic/English.
- **Focus timer**: persisted timer state survives app process death; completion is claimed exactly once (UI vs. alarm receiver) through `FocusTimerStore`; optional linked task; completion notification and focus-completed automation trigger; timer is restored after reboot/time change via saved snapshot.
- **Islamic Life**: offline prayer times with selectable calculation methods and an expanded city list (each city carries its time zone offset); optional prayer notifications; prayer check-in, Quran pages with daily target, Quran bookmarks, morning/evening adhkar counters with targets, and a tasbeeh/dhikr counter.
- **Assistant**: offline bilingual `LocalAssistant` intents (add task/project/event/note, complete/delete task, top priorities, plan day, weekly review, overdue tasks, search notes, daily summary, help); optional OpenAI-compatible cloud provider (configurable base URL and model, API key encrypted with Android Keystore AES-GCM, off by default); cloud replies are constrained to a validated action schema; destructive `delete_task` always requires explicit confirmation; chat history persisted in Room.
- **Inbox & Communications**: notification history with read/clear/delete; private share-sheet capture (`ACTION_SEND` text/plain) into offline `CommunicationAnalyzer` (summary, HIGH/MEDIUM/LOW priority, Arabic/English draft reply); copy reply or convert message into a linked task.
- **Automations**: local rules with triggers (set time daily, task completed, task overdue, habit checked in, focus session completed, project created) and actions (notify, create task, create note); template placeholders; enable/disable/delete; run logs; alarm scheduling for time rules and a WorkManager periodic overdue-task check with per-day deduplication.
- **Notifications**: channels for prayer, task, focus, automation, habit, calendar and communications; per-type toggles, quiet hours (prayer-by-default exemption), boot/time-zone rescheduling from saved snapshots, and recorded delivery decisions in the Inbox.
- **Phone Operator**: installed-app launcher plus web search, maps, dialer, SMS composer and email composer through documented Android intents; logs actions and results; no accessibility service or screen reading.
- **Settings**: language, theme, compact dashboard, prayer city/method, notification toggles, quiet hours, notification permission request, daily targets, AI provider presets/base URL/model/encrypted key management, app version.
- **Unit tests**: 50 JVM unit tests cover local assistant parsing (Arabic/English), assistant action validation/task matching, automation validation/catalog, communication analyzer, notification policy/quiet hours, planner recurrence/conflicts/habits, dashboard progress/defaults, prayer-time ordering/bounds and existing planner validation.

### Not implemented / explicit limitations
- No on-device verification has been performed for this batch; notifications, boot receivers, alarms, WorkManager, share-sheet capture and the Android Keystore path run only on a real device/emulator.
- Cloud AI is not tested against a live provider from this environment and stays disabled until the user supplies a base URL, model and API key. No API key is bundled. Network failure falls back to offline help text.
- Automation triggers are limited to the six listed triggers and three actions; there is no arbitrary webhook, email sending or SMS automation.
- Phone Operator cannot tap inside other apps or read their screens; it only hands off intents to those apps.
- Prayer timings are calculated offline from coordinates/method and device time zone; there is no adhan audio and DST/high-latitude edge cases are not specifically verified on device.
- The cloud provider uses blocking `HttpURLConnection` on a background dispatcher; no streaming responses.
- Communications capture is limited to text shared into MUSLIM or pasted manually; the app does not read SMS, email or WhatsApp inboxes.

### Verification
- Local build (Termux/ARM64): `:app:testDebugUnitTest :app:assembleDebug` — BUILD SUCCESSFUL, 50/50 tests passed, debug APK produced.
- CI (GitHub Actions, run 52784031012 on commit `437dec1`): PASSED — debug APK built and JVM unit tests passed. See `BUILD-VERIFICATION.md` for details, checksum and remaining device-verification gaps.


## Focus system & Focus City overhaul (January 2027, branch `batch-3-islamic-focus`)

### Implemented
- **Room v5** (`MIGRATION_4_5`): extends `focus_sessions` (planned minutes, real focused seconds, status, coins/points/streak bonus, deep focus, unique session key, day key, start/end timestamps, early flag, blocked count) and adds `focus_profile`, `city_items`, `focus_achievements` and the append-only `focus_reward_events` ledger with a unique `(sessionKey, kind)` index.
- **Rewards**: pure `FocusRewards` economy computes coins/XP from real focused time (1 coin per 2 completed minutes + completion bonus + 10% Deep Focus bonus + capped streak bonus; partial sessions pay 1 coin per 4 focused minutes with no bonuses, minimum 5 focused minutes; daily session-coin cap 400; user levels from points). `FocusRepository.finalizeSession` runs in one Room transaction with `sessionKey` deduplication, so retries/crashes can never pay twice. Reward breakdown and celebration data persist in `SharedPreferences` until dismissed; the reward ledger powers a new reward-history section in Stats.
- **City growth**: city XP combines placed-item XP, +50% road-adjacency bonus for connected buildings and direct focus growth (1 city XP per 3 focused minutes), computed from lifetime SQL aggregates so it never stops growing after 120 recent sessions. Five city stages (levels 1/2/4/6/8) unlock catalogue items and grow the isometric backdrop; stage unlock checks use stage levels rather than raw stage indices.
- **Store & placement**: 39 hand-drawn isometric items in 7 categories with premium 3D-style card renders, prices, category filters, locked-item reasons, ownership limits, selling via storage, tap-to-place/move on an 8×8 grid, rotation, upgrades costing coins, and persistence across restart.
- **Focus session UI**: hub with Focus / City / Stats tabs, circular countdown ring, focus/break phases, pause/resume, early-end confirmation, optional exit password (salted SHA-256), Deep Focus accessibility guard with allowed-apps list, completion/partial celebration with confetti, onboarding, stats charts, achievements and settings.
- **Design system**: shared dark navy/violet palette, glass surfaces, aurora background, gradient buttons, typography/shapes, consistent outlined focus icon set and restyled existing screens.

### Verification status
- Pure-JVM unit tests (`FocusRewardsTest`, 25 tests; 75 total) cover reward math, streaks, caps, levels, city XP including direct focus growth and lifetime aggregates, upgrade costs, placement rules, catalogue integrity, unlock stage/level gates and date helpers.
- Built locally (`:app:testDebugUnitTest :app:assembleDebug`) and installed-APK signature verified with `apksigner v1/v2`; see `BUILD-VERIFICATION.md` for hashes and CI run.
- **Not device-verified**: Compose rendering visuals on hardware, AlarmManager/Doze/reboot behaviour, accessibility blocking flow, Room 4→5 migration against an existing on-device database, WorkManager reminders and low-end performance. No physical Android device or emulator is available in this environment.
