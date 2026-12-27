# Wudase Mariam — modern Android app (Kotlin + Jetpack Compose + Material 3)

A rebuilt, modern-UI version of the "Widase/Wudase Mariam" prayer app, using the content
structure extracted from the original APK (`com.joy.widasemariam` v2.5):

- **13 prayer sections** — daily prayer (zeweter), Monday–Sunday cycle, and special chapters
  (Anqetse Birhan, Yiwedswea Melaekt, Melka Mariam, Melka Eyesus, Melka Edom)
- **3 languages** — Amharic (default), Ge'ez, English — switched at runtime from one JSON
- **Modern Material 3 UI** — top app bar, card list, today's weekday highlighted in gold,
  search, dark/light theme, reader with adjustable text size (A−/A+) and system share sheet
- **Fully offline** — all content bundled in `app/src/main/assets/wudase_mariam.json`
  (same file as the PWA version), no INTERNET permission needed
- **Daily prayer reminder** (the standout feature): bell icon on the home screen opens a
  settings page — enable/disable, time picker, per-day chips (Amharic/Ge'ez day names),
  "today's prayer" vs "daily prayer". Implemented with `WorkManager` (24 h periodic work
  with the first run scheduled at the chosen time), a `BootReceiver` so it survives
  reboots, a HIGH-importance notification channel, and `POST_NOTIFICATIONS` runtime
  permission on Android 13+. Tapping the notification deep-links into the matching prayer
- Fresh original icon (generated), not the original developer's assets

## Build

Requires JDK 17 and Android Studio (Ladybug or newer):

```bash
cd WudaseMariamAndroid
gradle assembleDebug           # or open the folder in Android Studio and press Run
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`
Release: `gradle assembleRelease` (minified; sign with your own keystore in Play Console).

## Project layout

```
app/src/main/assets/wudase_mariam.json     content (13 parts x 3 languages) + UI labels
app/src/main/java/com/wudase/mariam/
  MainActivity.kt                          entry point
  WudaseApp.kt                             NavHost + app state (lang/theme/text scale)
  data/Models.kt                           Lang / Part / AppContent
  data/ContentRepository.kt                parses the JSON asset with org.json
  ui/HomeScreen.kt                         grouped card list, search, today badge, lang menu, theme
  ui/ReaderScreen.kt                       prayer reader, A-/A+, share
  ui/theme/                                Material 3 light/dark color schemes
```

## Content note

The prayer texts are the traditional Wudase Mariam liturgy of the Ethiopian Orthodox
Tewahedo Church, extracted from the original app's string resources (see
`/home/user/extracted/` for the reverse-engineering report). Sections the original app
left as placeholders are shown as-is.
