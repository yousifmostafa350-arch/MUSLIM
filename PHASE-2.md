# Phase 2 — Productivity

## Scope
- Tasks: create, complete/reopen, delete and describe.
- Projects: create, describe and delete.
- Notes: create and delete with local persistence.
- Calendar: create and delete local events.
- Habits: create, set a weekly target, mark complete for today and undo.
- Room schema v2 with an explicit migration from v1.
- Planner UI integrated into the existing navigation.

## Verification
CI builds the debug APK and runs JVM unit tests. Runtime migration and UI behavior still require emulator/device testing.

## Remaining in Phase 2
Editing existing records, date/time pickers, recurring events, project stages, note search, habit history/streaks and external calendar integration are not implemented in this increment.
