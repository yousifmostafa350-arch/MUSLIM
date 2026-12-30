# MUSLIM

Your Personal Life Operating System.

Android app built with Kotlin, Jetpack Compose and Material 3. Arabic first (RTL), English second (LTR), with a dark navy/blue/purple theme and a light theme.

Development is organized into independently testable phases. Phase 1 establishes the app foundation, design system, navigation, local persistence and dashboard. See:

- [`PHASE-1.md`](PHASE-1.md) — foundation, theme, Room v1, dashboard
- [`PHASE-2.md`](PHASE-2.md) — productivity (tasks, projects, notes, calendar, habits, reviews)
- [`PHASE-3-4.md`](PHASE-3-4.md) — focus, Islamic life, notifications and the Life OS batch
- [`BUILD-VERIFICATION.md`](BUILD-VERIFICATION.md) — local and CI build/test status

## What the app covers

- **Home** — greeting, prayer-time strip, daily progress rings, quick actions and a compact/full dashboard toggle.
- **Planner** — tasks (priority, due date, subtasks, tags, categories, recurrence, archive), projects and milestones, notes (pinning, categories, linking), calendar events (recurrence, reminders, conflict warnings) and habits (weekly targets, streaks, optional reminders). Daily and weekly reviews are saved as notes.
- **Focus** — 15/25/45/60 minute timer with pause/resume/reset, optional linked task, persisted countdown that survives the app being closed, and completion notifications.
- **Assistant** — an offline-first bilingual assistant that understands add task/project/event/note, complete task, delete task (with confirmation), top priorities, plan my day, weekly review, overdue tasks, search notes, daily summary and help. Optional OpenAI-compatible cloud provider uses a user-supplied API key stored with Android Keystore encryption; proposed actions are validated before execution and deletes always require confirmation.
- **Islamic Life** — offline prayer times for many cities and calculation methods, optional prayer reminders, five-prayer daily log, Quran pages and bookmarks, morning/evening adhkar counters and a tasbeeh/dhikr counter.
- **Inbox & Communications** — a searchable notification history plus a communications triage screen. Text shared from other apps into MUSLIM is analyzed fully offline (summary, priority, bilingual draft reply) and can be turned into a linked task.
- **Automations** — local rules triggered by time of day, task completed, overdue task, habit check-in, focus session completion or project creation; actions send a notification or create a task/note. Includes run logs.
- **Phone Operator** — launches apps and opens web search, maps, dialer, SMS and email composer using documented Android intents only. No accessibility service, no screen scraping and no hidden taps.
- **Settings** — language, theme, compact dashboard, prayer city/method, notification toggles with quiet hours, daily targets, AI provider configuration and app version.

## Data & privacy

- Everything except optional cloud AI runs on-device. Room database version 4 ships explicit migrations from v1 → v2 → v3 → v4 (no destructive fallback).
- The cloud AI key is stored encrypted via Android Keystore (`SecureSecretStore`); no API key is bundled or hardcoded, and cloud AI is off until the user enables it in Settings.
- Reminders use Android `AlarmManager` (inexact) and WorkManager, so Android may delay delivery; prayer reminders are notifications, not adhan audio.
- Background/notification/boot behaviour still needs physical-device verification. See `PHASE-3-4.md` for the exact verification status of each feature.

## Build

Requirements: JDK 17+ (CI uses 17), Android SDK Platform 35 and Build-Tools 35.0.0 (`compileSdk = 35`).

```bash
# from the repository root
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

> On an ARM64 Linux/Termux device the Maven `aapt2` x86-64 binary cannot run; install the Termux `aapt2` package and pass `-Pandroid.aapt2FromMavenOverride=/path/to/aapt2`. This is only a local workaround and is not needed on CI or desktop.
