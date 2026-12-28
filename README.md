# MUSES

100% native **Kotlin + Jetpack Compose** Android client based on [lucaisgrowing/muse-switcher](https://github.com/lucaisgrowing/muse-switcher).

## Stack

- **Language:** Kotlin 2.1.0
- **UI:** Jetpack Compose + Material 3
- **Isolation:** Android WebView Multi-Profile (`androidx.webkit`)
- **Networking / Sync:** OkHttp, WebDAV sync, `.musebackup` (`PBKDF2-SHA256` + `AES-256-GCM`)
- **CI/CD:** GitHub Actions workflow (`.github/workflows/build-android.yml`) triggered manually via `workflow_dispatch` or on `v*` tags

## Project Structure

- `app/src/main/java/org/museswitcher/android/` — Native Kotlin source code
  - `MainActivity.kt` — Entry point and app orchestration
  - `data/` — Account storage, routing, backup crypto, cookie parser, WebDAV sync, notifications, updater
  - `net/` — Per-account proxy management
  - `ui/` — Jetpack Compose screens (`MainScreen`, `SettingsScreen`, `Dialogs`, `Strings`, `theme/`)
  - `webview/` — Multi-profile WebView pool, JS bridge, and media download helper
- `app/src/main/res/` — Android resources (icons, themes, strings, XML configs)
- `app/src/test/java/org/museswitcher/android/` — Kotlin unit tests
- `.github/workflows/build-android.yml` — Android APK build & release workflow

## Building the APK

The GitHub Actions workflow builds a release APK only when manually dispatched (`Actions → Build Android APK → Run workflow`) or when a `v*` tag is pushed.

Locally:

```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon assembleRelease
```
