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
| Background work | WorkManager (self-rescheduling one-time work) |
| Widget | Jetpack Glance 1.2 |
| Graphics | Compose `Canvas`: charts, the wheel, the sky |
| Tests | JUnit unit tests, run on every push by GitHub Actions |
| Min / target SDK | 26 (Android 8.0) / 37 |

## How it fits together

```mermaid
flowchart LR
    Routine["Cloud routine<br/>(every day at 9:00)"] -->|"briefing HTML + index.json"| Pages["GitHub Pages"]
    Pages -->|"Retrofit"| Data["BriefingData.kt<br/>fetchIndex / loadPage"]
    Data --> Files[("Saved files<br/>in app storage")]
    Data --> VM["BriefingViewModel"]
    Worker["DailyCheck.kt<br/>WorkManager, 9:00–13:00"] --> Data
    Worker --> Notification["Notification"]
    Files --> Widget["BriefingWidget.kt<br/>(Glance)"]
    VM --> UI["Compose screens"]
    Room[("Room: budget.db")] --> BudgetVM["BudgetViewModel"] --> UI
```

## Project structure

All code is in `app/src/main/java/com/nmanojlovski/briefing/`:

| File | What it does |
|---|---|
| `MainActivity.kt` | Navigation between screens, light/dark switch |
| `Screens.kt` | Main menu, list of briefings, briefing reader |
| `BriefingData.kt` | Downloading and saving `index.json` and briefing pages, `BriefingViewModel` |
| `BriefingWebView.kt` | Shows a briefing (online or the saved copy) |
| `DailyCheck.kt` | Background check and notification |
| `BriefingWidget.kt` | Home screen widget |
| `Archive.kt` | Archive and the 10-day clean-up |
| `BudgetData.kt` | Room database, `BudgetViewModel`, monthly totals |
| `BudgetScreen.kt`, `BudgetEntryScreen.kt`, `BudgetCharts.kt` | Budget screens and charts |
| `WheelScreen.kt` | Spin the wheel |
| `Sky.kt` | Sunrise/sunset calculation and the sky drawing |
| `ThemeSetting.kt`, `ui/theme/` | Colours, fonts, light/dark mode |

Unit tests are in `app/src/test/`: notification timing, the clean-up rules, wheel maths, budget
totals and the sunrise/sunset calculation.

## Building

1. Open the project in Android Studio (it uses the JDK set in `gradle/gradle-daemon-jvm.properties`).
2. Connect a phone with USB debugging and press **Run**.

From the command line:

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # APK in app/build/outputs/apk/debug/
```

Every push also builds the app on GitHub Actions; the debug APK can be downloaded from the run's
**Artifacts**.
