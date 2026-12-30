# Phase 1 — Foundation

## Included
- Kotlin Android application using Jetpack Compose and Material 3.
- MVVM ViewModel and repository separation.
- Room persistence for the home dashboard and its widgets.
- DataStore persistence for language and compact-dashboard preferences.
- Seven-section bottom navigation.
- Arabic and English interface labels, with RTL/LTR layout switching.
- Dark navy/blue/purple design system.
- GitHub Actions workflow for debug APK builds and JVM unit tests.

## Not included yet
Planner features, AI execution, app blocking, notification access, communication automation, phone accessibility operator, Islamic tracking and background automation are later phases.

## Verification
The GitHub Actions workflow builds :app:assembleDebug and runs :app:testDebugUnitTest. Do not treat this phase as verified until the workflow reports success.
