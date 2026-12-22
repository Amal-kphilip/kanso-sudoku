# Kanso Sudoku — Editorial Android Sudoku in Kotlin & Jetpack Compose

A native Android Sudoku application crafted in **Kotlin**, **Jetpack Compose**, and **Material 3**, engineered for 60/120fps tactile fluidity, logical clarity, and calm sound/haptic design.

## Module & Package Structure

```text
sudoku-android/
├── gradle/libs.versions.toml         # Version Catalog (Kotlin 2.0.21, Compose BOM, Room, DataStore)
├── scripts/generate_audio_assets.py  # Synthesizes 16-bit 44.1kHz PCM WAV cues into res/raw/
├── domain/                           # Pure Kotlin JVM Puzzle & Deduction Engine (zero Android deps)
│   └── src/
│       ├── main/kotlin/com/atelier/sudoku/domain/
│       │   ├── model/                # Difficulty, CellPosition, 9-bit NotesMask, Cell, SudokuBoard
│       │   └── engine/               # MRV Bitmask SudokuSolver, SudokuGenerator, SmartHintEngine
│       └── test/kotlin/...           # JUnit 4 tests for uniqueness, daily seeds, waves & hints
└── app/                              # Android Jetpack Compose + Material 3 Application
    └── src/
        ├── main/
        │   ├── res/raw/              # tap_wood, pluck_marimba, thud_mistake, chime_complete, tick_paper
        │   └── java/com/atelier/sudoku/
        │       ├── audio/            # FeedbackController & SoundPool/Vibrator AndroidFeedbackController
        │       ├── data/
        │       │   ├── local/        # Room SudokuDatabase, GameDao, ActiveGameEntity, GameHistoryEntity
        │       │   ├── preferences/  # DataStore UserPreferences & UserPreferencesRepository
        │       │   └── repository/   # SudokuRepository (auto-save, win/daily streaks, stats)
        │       ├── ui/
        │       │   ├── components/   # 60/120fps SudokuBoardView & DailyCalendarCard
        │       │   ├── navigation/   # Predictive-back shared-axis SudokuNavHost
        │       │   ├── preview/      # Sample domain/UI states for @Preview composables
        │       │   ├── screens/      # HomeScreen, GameScreen, StatsScreen, SettingsScreen
        │       │   ├── theme/        # Warm Paper, Slate Ink, OLED Night & Dynamic Material You
        │       │   └── viewmodel/    # UDF StateFlow ViewModels with SavedStateHandle recovery
        │       ├── MainActivity.kt   # enableEdgeToEdge() with live system-bar contrast
        │       └── SudokuApplication.kt
        └── test/java/...             # App-layer statistics & streak aggregation JUnit tests
```

## Build & Run Tests

```bash
# Run pure-Kotlin puzzle engine + app unit tests
./gradlew test

# Build installable Debug APK
./gradlew assembleDebug
```
