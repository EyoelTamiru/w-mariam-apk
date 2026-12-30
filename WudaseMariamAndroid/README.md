# Wudase Mariam — Android app

A Kotlin and Jetpack Compose prayer app for the Ethiopian Orthodox Tewahedo Church.

## App features

- Amharic and Ge’ez prayer text, bundled locally in `app/src/main/assets/wudase_mariam.json`.
- A focused home layout with the daily prayer first, then Sunday through Saturday, followed by available special prayers. The home list uses a single bold title per row, compact localized weekday names, and a subtle highlight for today.
- Search and row numbering are omitted from the home screen. Melka Eyesus is available in the list in both languages. Melka Edom remains in the bundled content source but is intentionally hidden from the main list. The supplied Amharic Melka Eyesus text is an edition notice; the supplied Ge’ez text contains the full prayer.
- Prayer reader with adjustable type size, a clear reading surface, and back navigation.
- Light/dark theme and language selection.
- Optional daily prayer reminders with time and weekday settings.
- Offline prayer reading; the prayer text is bundled with the app.

## Build

Open `WudaseMariamAndroid` in Android Studio with JDK 17 and a compatible Android SDK, then run the `app` configuration. For command-line builds, use an installed Gradle version compatible with the Android Gradle Plugin configured in `build.gradle.kts`:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project layout

```text
app/src/main/assets/wudase_mariam.json
app/src/main/java/com/wudase/mariam/
  MainActivity.kt
  WudaseApp.kt
  data/Models.kt
  data/ContentRepository.kt
  data/ReminderPrefs.kt
  ui/HomeScreen.kt
  ui/ReaderScreen.kt
  ui/ReminderScreen.kt
  ui/theme/
```
