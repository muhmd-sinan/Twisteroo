# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.tonguetwister.ExampleUnitTest"

# Run instrumented (Android) tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Lint
./gradlew lint

# Clean build
./gradlew clean assembleDebug
```

## Architecture

Single-module Android app (`app/`) using MVVM with Jetpack Compose. Package namespace: `com.example.tonguetwister`.

### Layers

**UI** (`ui/`) — Compose screens and ViewModel
- `MainActivity` sets up the `NavHost` with two routes: `main` (flip card) and `history`
- `MainViewModel` holds `StateFlow`s for the current Malayalam/English twisters and flip state
- `ViewModelFactory` manually wires `MainViewModel` with its dependencies (no DI framework)

**Repository** (`repository/TongueTwisterRepository`) — single source of truth
- Loads all twisters from CSV at construction time into in-memory lists
- `getDailyTongueTwister(language)` returns today's twister (persisted via `DailyTwisterPreferences`) or picks a new random one
- `getNewRandomTwister(language, currentId)` picks a fresh random twister, updates prefs, and saves to history

**Data** (`data/`) — Room database
- Single entity: `TongueTwisterHistory` (id, text, language)
- `AppDatabase` is a singleton accessed via `AppDatabase.getDatabase(context)`
- History is written every time a new twister is selected; cleared via `MainViewModel.clearHistory()`

**Preferences** (`preferences/DailyTwisterPreferences`) — SharedPreferences wrapper
- Stores today's date and the selected twister ID per language (`daily_Malayalam_id`, `daily_English_id`)
- Returns `null` when the date has changed, triggering a new daily selection

**Util** (`util/CsvReader`) — reads `assets/*.csv` files
- CSV format: `id,text,difficulty` (header row skipped, difficulty column ignored)
- Source of truth for twister content; JSON files in assets are unused by the current code

### UI interaction model

- **Tap card** → `viewModel.flipCard()` — rotates card 180° (Y-axis spring animation) to show Malayalam ↔ English
- **Long-press card** → `viewModel.refreshTwister()` — fetches a new random twister for the currently visible language
- **Tap logo** → navigates to `HistoryScreen`
- `AnimatingText` plays a scramble-then-reveal character animation whenever its `text` input changes

### Key data flow

```
CSV assets → CsvReader → TongueTwisterRepository (in-memory lists)
                              ↓
              DailyTwisterPreferences (SharedPreferences)
              AppDatabase / TongueTwisterHistoryDao (Room)
                              ↓
                       MainViewModel (StateFlow)
                              ↓
               MainActivity / Compose UI
```

### Notification stubs

`DailyNotificationWorker` and `DailyTongueTwisterWorker` under `notification/` are empty files. `NotificationSettingsScreen` and `SettingsScreen` under `ui/screens/` exist but are not yet wired into the nav graph.

### Adding twisters

Edit `app/src/main/assets/malayalam_tongue_twisters.csv` or `english_tongue_twisters.csv`. Format: `id,text,difficulty` with a header row. The `id` column must be unique per language; it is used to persist today's selection and deduplicate history.
