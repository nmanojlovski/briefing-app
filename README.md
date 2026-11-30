# Personal app

[![Build](https://github.com/nmanojlovski/briefing-app/actions/workflows/build.yml/badge.svg)](https://github.com/nmanojlovski/briefing-app/actions/workflows/build.yml)

A personal Android app built with **Kotlin** and **Jetpack Compose**. It started as a reader for my
daily morning briefing and grew into a small toolbox: a news briefing with offline reading, a home
screen widget and a daily notification, a monthly budget with charts, and a spin-the-wheel picker.

## Features

### Daily briefing
- Every morning a scheduled cloud job writes a newspaper-style briefing (world geopolitics,
  Macedonian headlines and TV news, 5 history facts, 5 geopolitics facts) and publishes it to
  GitHub Pages, together with an `index.json` list of all briefings
  ([daily-briefing](https://github.com/nmanojlovski/daily-briefing)).
- The app shows the list grouped by month, with pull-to-refresh, and opens each briefing in a WebView.
- **Offline reading:** every opened briefing is saved on the phone, and today's one is downloaded
  in the background before you even open it.
- **Archive:** ★ keeps a briefing for good; other saved copies are deleted after 10 days.
- **Daily notification:** a background check runs hourly from 9:00 to 13:00 and notifies only once
  today's briefing is actually published.
- **Home screen widget** with the day's top 3 headlines; tapping it opens the briefing.

### Budget
- Deposits and spending in MKD, each with a category, an optional note and a date.
- One month at a time: balance, a **donut chart** of spending by category, and **bars** for money
  in vs. out over the last 6 months. Both charts are drawn by hand on a Compose `Canvas`.
- Stored in a local **Room** database; the screens update automatically through `Flow`.

### Spin the wheel
- Type up to 20 names, spin, and the wheel picks one at random (with an easing animation and a
  haptic buzz). The names are remembered.

### Look and feel
- Light / dark mode with a sun/moon button and a fade transition; briefing pages switch too.
- The main menu header shows a sky that follows the real time of day in Skopje: the sun moves
  between sunrise and sunset, and at night a moon and stars come out.

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin 2.2, coroutines, `Flow` |
| UI | Jetpack Compose, Material 3, Navigation Compose with type-safe routes |
| Networking | Retrofit 3 + kotlinx.serialization |
| Storage | Room 2.8 (KSP), files in app storage, SharedPreferences |
| Architecture | MVVM with repositories, feature packages |
| Dependency injection | Hilt (incl. `@EntryPoint` for the worker and the widget) |
| Background work | WorkManager (self-rescheduling one-time work) |
| Widget | Jetpack Glance 1.2 |
| Graphics | Compose `Canvas`: charts, the wheel, the sky |
| Tests | JUnit + coroutines-test with fakes, Room in-memory tests, Compose UI tests |
| CI | GitHub Actions: unit tests and an APK on every push, device tests on an emulator |
| Min / target SDK | 26 (Android 8.0) / 37 |

## Architecture

The app follows the MVVM pattern recommended for Android, in three layers:

- **UI**: Compose screens. They only show state and report clicks.
- **ViewModels** (`@HiltViewModel`): hold each screen's state and survive screen rotation.
- **Repositories**: the only classes that touch the network, files, Room or SharedPreferences.

**Hilt** creates the shared objects once (Retrofit, the Room database, the repositories) and
injects them into the classes that need them. Repositories are interfaces bound to their real
classes in `di/RepositoryModule.kt`, so tests can hand the ViewModels fakes instead. The background worker and the widget are created
by Android itself, so they get their dependencies through an `@EntryPoint`.

```mermaid
flowchart TB
    subgraph UI["UI (Jetpack Compose)"]
        Home["HomeScreen"]
        Briefings["BriefingScreens"]
        Budget["BudgetScreen / BudgetEntryScreen"]
        Wheel["WheelScreen"]
    end
    subgraph VM["ViewModels (@HiltViewModel)"]
        BVM["BriefingViewModel"]
        BuVM["BudgetViewModel"]
        WVM["WheelViewModel"]
        SVM["SettingsViewModel"]
    end
    subgraph Data["Repositories (@Singleton)"]
        BR["BriefingRepository"]
        BuR["BudgetRepository"]
        WR["WheelRepository"]
        SR["SettingsRepository"]
    end
    Briefings --> BVM --> BR
    Home --> BVM
    Home --> SVM --> SR
    Budget --> BuVM --> BuR --> Room[("Room: budget.db")]
    Wheel --> WVM --> WR --> Prefs[("SharedPreferences")]
    BR --> Api["Retrofit → GitHub Pages"]
    BR --> Files[("Saved briefings")]
    Worker["DailyCheck worker"] -. "@EntryPoint" .-> BR
    Widget["Home screen widget"] -. "@EntryPoint" .-> BR
```

The briefings themselves come from a scheduled cloud job that writes each day's briefing and
`index.json` to GitHub Pages ([daily-briefing](https://github.com/nmanojlovski/daily-briefing)).

## Project structure

All code is in `app/src/main/java/com/nmanojlovski/briefing/`:

| Package | What's in it |
|---|---|
| `feature/briefing/` | Briefing list and reader, `BriefingRepository`, `BriefingViewModel`, archive rules, the daily background check and notification |
| `feature/budget/` | Room database, `BudgetRepository`, `BudgetViewModel`, monthly totals, screens and charts |
| `feature/wheel/` | Spin the wheel, `WheelRepository` and `WheelViewModel` |
| `feature/home/` | Main menu and the time-of-day sky |
| `settings/` | Light/dark mode: `SettingsRepository` and `SettingsViewModel` |
| `widget/` | Home screen widget (Glance) |
| `di/` | Hilt module (Retrofit, Room) and the entry point for the worker and the widget |
| `ui/` | Theme and shared components |
| root | `PersonalApp` (Hilt), `MainActivity` (navigation, light/dark switch) |

## Tests

| Kind | Where | What |
|---|---|---|
| Unit tests (JVM) | `app/src/test/` | All four ViewModels with fake repositories; notification timing, archive clean-up rules, budget totals, wheel maths, sunrise/sunset |
| Device tests | `app/src/androidTest/` | The Room DAO with an in-memory database; the budget screens through Compose UI tests (empty month, an entry in the list, filling in the form) |

Both run on every push: unit tests directly, device tests on an Android emulator.

## Building

1. Open the project in Android Studio (it uses the JDK set in `gradle/gradle-daemon-jvm.properties`).
2. Connect a phone with USB debugging and press **Run**.

From the command line:

```bash
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # device tests (phone or emulator connected)
./gradlew assembleDebug              # APK in app/build/outputs/apk/debug/
```

Every push also builds the app on GitHub Actions; the debug APK can be downloaded from the run's
**Artifacts**.
