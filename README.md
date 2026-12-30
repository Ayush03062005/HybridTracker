# HybridTracker

An offline-first Android app for hybrid athletes combining strength training (progressive overload) and live GPS run tracking in a single, distraction-free dark-mode interface.

## Highlights
- **Offline-First Architecture:** All schedules, custom exercise templates, sets, workout logs, and run history are persisted locally with **Room**.
- **Background-Safe Tracking:** Dual Android **Foreground Services** (`RestTimerService` and `RunTrackingService`) keep rest countdowns and GPS route tracking active even when the screen is locked.
- **Custom Compose Canvas Analytics:** Zero third-party charting dependencies—lifting volume progression line charts, weekly mileage bar charts, and pace splits are drawn natively with Jetpack Compose `Canvas`.
- **Clean MVVM + Unidirectional State:** A shared `HybridViewModel` exposes Room `Flow` streams and service states via `StateFlow` across all screens.
- **Minimalist Dark UI:** Built with Material 3 using a 60-30-10 dark palette (`#B8FF00` accent) and tabular numerals (`tnum`) to eliminate number jitter on live timers.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **State & Concurrency:** ViewModel, Coroutines, `StateFlow`, `Flow`
- **Persistence:** Room (SQLite) with KSP
- **Location & Services:** `FusedLocationProviderClient`, Android Foreground Services (`location`, `specialUse`)
- **Testing:** JUnit 4

## Screens
- **Today:** Session hero card synced live with the day's exercise/set count, interactive 7-day strip (past summaries & single-day overrides), and full weekly routine editor.
- **Lift:** Split switcher (`Full Body A / B / C`), dynamic set management (`+ Add Set` / `− Remove`), customizable exercise templates, and a floating rest timer bar.
- **Run:** Map-first layout with live GPS route drawing, elapsed time, distance, rolling pace, elevation gain, and state-driven `Start` / `Pause` / `Resume` / `Finish` controls.
- **Stats:** Room-backed lifting volume trends, weekly running distance bars, and pace split breakdowns with clean empty states for first-time users.

## Planned Enhancements (v1.1+)
- Interactive vector street map tiles via MapLibre Native
- GPX route export & sharing
- Health Connect synchronization