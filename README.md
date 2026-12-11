# Lamma (لَمَّة) - Android Scorekeeper for Trix & Tarneeb

Lamma is an offline-first native Android application built with **Kotlin**, **Jetpack Compose**, and **Room** for managing real-world **Trix** and **Tarneeb** card game sessions.

## Key Features

- **Independent Rule Engines**
  - **Trix:** Classic, Complex, Partnership, Complex Partnership (all 5 contracts, 4 kingdoms, doubling & self-doubling rules, customizable house rules).
  - **Tarneeb:** Classic, Syrian 41, Egyptian (Double/Redouble), Tarneeb 400 (tiered bid multipliers & partner non-negative win condition), and Custom Ruleset.
- **Strict Mathematical Validation**
  - Validates trick sums (= 13), diamond counts (= 13), queen counts (= 4), unique Trix finish orders, bid ranges, and escalating minimum bid totals.
  - Prevents silent invalid entries while allowing logged manual overrides.
- **Palestinian Commentary & Offline Audio**
  - Built-in Palestinian Arabic commentary engine across 8 contextual categories and 3 intensity levels with anti-repetition queuing.
  - Bundled offline WAV sound effects + offline Arabic voice playback + local MP3/WAV voice pack import.
- **Offline-First Persistence & Backup**
  - Room SQLite database with instant auto-save, Undo/Redo stack, full audit log, and JSON export/import for transferring data across devices.
- **Statistics & Reports**
  - Player leaderboard with custom Canvas chart, win/loss records, highest/lowest scores, per-game breakdown, head-to-head rivalries, and partnership statistics.
- **Bilingual & Luxury Visual Identity**
  - Full Arabic (RTL, default) and English (LTR) support with instant in-app switching.
  - Original SVG / Android Vector Drawables and Adaptive Launcher Icon (zero emojis).

## Building Release APK via GitHub Actions

1. Upload and extract the contents of `Lamma.zip` into the root of your `Lamma` GitHub repository so that `.github/workflows/release-apk.yml`, `settings.gradle.kts`, and `app/` are at the repository root.
2. Push to `main` (or trigger **Build & Publish Lamma Release APK** manually from the **Actions** tab).
3. GitHub Actions automatically runs:
   - `gradle testReleaseUnitTest` (Trix, Tarneeb, and Commentary unit tests)
   - `gradle lintRelease`
   - `gradle assembleRelease`
4. Download `Lamma-v1.0.0-release.apk` directly from the workflow **Artifacts** or **GitHub Releases**.

### Configuring Your Own Release Signing Key (Recommended for Production)

Never commit `.jks` keystores or passwords to the repository. Add these four encrypted secrets in **Settings -> Secrets and variables -> Actions**:

- `KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file
- `KEYSTORE_PASSWORD`: Keystore password
- `KEY_ALIAS`: Signing key alias
- `KEY_PASSWORD`: Signing key password

If these secrets are not yet configured, the workflow generates a temporary signing key in memory so you immediately receive an installable Release APK.
