# Codebase Documentation

## Architecture
The application uses **Android Jetpack Compose** for native UI, following the **MVVM (Model-View-ViewModel)** architectural pattern. Data persistence is handled via an offline-first **Room Database** to simulate end-to-end functionality without an external server.

## Directory Structure
- **`data/local/`**: Contains Room components (`Entities`, `DAOs`, and `IMSDatabase`). Models the app's core constraints (Users, Timetables, Attendance).
- **`data/repository/`**: Abstraction layer for data access. ViewModels interact exclusively with `AuthRepository`, `TimetableRepository`, and `AttendanceRepository`.
- **`session/`**: Contains `UserSession.kt`, which maintains the current simulated user's state (Role, Batch, User ID) across the app lifecycle.
- **`ui/navigation/`**: Centralized Jetpack Navigation routing logic. Defines typed sealed `Screen` classes and a `NavGraph` for transitioning between dashboard, timetable, and attendance views.
- **`ui/theme/`**: Global Compose design tokens (`Color.kt`, `Type.kt`, `Theme.kt`), ensuring strict adherence to the high-fidelity Figma specifications.
- **`ui/{feature}/`**: Feature-specific UI logic containing Screens and ViewModels:
  - **`auth/`**: Login entry point. Facilitates role-switching (Student vs Teacher).
  - **`dashboard/`**: Role-specific landing pages displaying modular metrics.
  - **`timetable/`**: Drag-and-drop schedule rendering components and data-state logic.
  - **`attendance/`**: Screens for recording attendance, previewing summaries, and reviewing module reports. 

## End-to-End Simulation Workflow
As a server is not present, initial application launch triggers the `IMSApplication` class to pre-populate the Room Database with dummy structural data (Students, Teachers, Subject hierarchies). 
The `LoginScreen` uses these records to securely attach session-state upon login. Subsequent updates (e.g., Attendance Marking) apply directly mapped state mutations into `Entities` guaranteeing real-time reactive UI updates via Kotlin Coroutines and `Flow` collections.

## Implemented Functionalities
- **Authentication and Session**: Role-based login (Teacher/Student), in-memory session persistence, and working logout flow for both roles.
- **Dashboards**: Separate Student and Teacher dashboards with quick stats, announcements, and settings controls (language/currency/time-zone style options).
- **Timetable**: Student and Teacher timetable views with drag-drop editing (teacher), subject-batch filtering (including All options), week switching, clash validation, and a consistent subject-color legend.
- **Attendance Marking**: Batch and subject selection, per-student present/absent marking, submission flow, and post-submit confirmation.
- **Attendance Reports**: Batch-aware report generation, subject filtering, student percentage computation, and quick report access directly from attendance selection flow.
- **Data Consistency**: Shared Room entities/repositories ensure subject, batch, timetable, and attendance data stay aligned across all screens.

## Build Properties
The `APP_IDENTIFIER` constraint is successfully enforced via `buildConfigField` inside `app/build.gradle.kts`.
