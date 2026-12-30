# Phase 2 — Productivity

## Implemented
- Tasks: create, edit, complete/reopen, delete, set priority and optional deadline.
- Tasks can be linked to projects; editing preserves completion state and creation time.
- Projects: create, edit, delete, and show completion progress from linked tasks.
- Deleting a project unlinks its tasks instead of deleting them.
- Notes: create, edit, delete, and search by title or content.
- Calendar: create, edit, delete, and filter events by day, week, or month.
- Habits: create, delete, mark today's completion, set a weekly target, show this week's completion count/progress, and calculate the current streak from saved check-in history.
- Room schema v2 with an explicit migration from v1.
- Daily and weekly reviews with three reflection prompts, saved in the existing local notes store and shown in review history.
- Planner UI integrated into the existing navigation.
- Date-time input is validated strictly; malformed values and trailing input are rejected.

## Verification
CI builds the debug APK and runs JVM unit tests. Runtime migration and UI behavior still require emulator/device testing. Do not treat a successful CI build as device verification.

## Remaining
- Native date/time pickers and clearer validation feedback in the UI.
- Recurring calendar events and scheduled reminders/notifications.
- Richer review editing/history controls and detailed habit statistics.
- Richer note categories and project stages.
- External calendar integration.
