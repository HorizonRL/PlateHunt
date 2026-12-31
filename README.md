<div align="center">

# PlateHunt

**Spot licence plates from other countries while you travel, and collect them all with friends.**

![status: in progress](https://img.shields.io/badge/status-in%20progress-e3a008) ![Android: Kotlin](https://img.shields.io/badge/Android-Kotlin-7f52ff) ![Firebase: sync](https://img.shields.io/badge/Firebase-sync-f5820d)

<img src="docs/media/demo.gif" width="300" alt="Sign-in, a trip with five countries, a new country celebration and the summary">

</div>

> **Status:** the app builds and its tests pass. Not on Google Play yet, see [Publishing](#publishing-to-google-play).

## Features

- **Trips**: each trip is a set of unique countries (keyed by the plate's distinguishing sign: `D`, `NL`, `CH`…).
- **Autocomplete** by plate code or country name, including local names and accents (`deutsch`, `osterreich`, `Holland`, `GB`→UK).
- **Trip country (optional)**: shows how far each plate is from home, in km, capital to capital.
- **Celebration** (confetti, haptics) when a country is new across *all* your trips.
- **Summary tab**: unique countries, total trips, best trip, average per trip, farthest plate, Europe collection.
- **Google sign-in** + **shared trips**: share a 6-letter code (or `platehunt://join/CODE` link); everyone can add plates live.
- Light / dark / auto theme. Works offline and syncs when back online.

Stack: Kotlin, Jetpack Compose (Material 3), Firebase Auth + Cloud Firestore, Credential Manager.

## Screenshots

<img src="store/screenshots/2-trip-dark.png" width="240" alt="A trip with five countries"> <img src="store/screenshots/3-new-country.png" width="240" alt="New country celebration"> <img src="store/screenshots/4-summary.png" width="240" alt="Summary of all trips">

## Project layout

| Path | What |
|---|---|
| `app/src/main/kotlin/com/platehunt/app/data/Countries.kt` | Plate codes, names, aliases, coordinates, search, distance |
| `app/src/main/kotlin/com/platehunt/app/data/Repositories.kt` | Firebase Auth, Firestore trips/invites, settings |
| `app/src/main/kotlin/com/platehunt/app/ui/` | Screens: sign-in, trips, trip detail, summary |
| `firestore.rules` | Security rules (members-only trips, join-by-code, leave) |
| `hosting/` | Privacy policy + account deletion pages (https://platehunt-game.web.app) |

## Firebase (already set up)

- Project: `platehunt-game` (console: https://console.firebase.google.com/project/platehunt-game)
- Android app `com.platehunt.app`, Google sign-in enabled, Firestore in `eur3` (Europe).
- Client config lives in `firebase.properties` (not secret; it ships in the APK).
- Registered SHA-1s: debug key and the upload key.

Deploy rule or page changes:

```powershell
firebase deploy --only firestore,hosting
```

## Build

```powershell
.\gradlew testDebugUnitTest assembleDebug
.\gradlew bundleRelease
```

The release bundle is `app/build/outputs/bundle/release/app-release.aab`, signed with the **upload key**.

### ⚠️ The upload key: back it up

`platehunt-upload.jks` and `keystore.properties` (password inside) are git-ignored. Copy both
somewhere safe, like a password manager. If you lose them you can ask Google to reset the upload key, but it's a hassle.

## Publishing to Google Play

1. Create a developer account at https://play.google.com/console (one-time $25).
2. **Create app** → name `PlateHunt`, Game, Free.
3. **Testing → Internal testing → Create release** → upload `app-release.aab`. Accept **Play App Signing**.
4. **Important for Google sign-in:** Play re-signs the app with its own key. Copy the **App signing key SHA-1** from
   *Test and release → App integrity → App signing*, then register it:
   ```powershell
   firebase apps:android:sha:create 1:588383647899:android:f11395aba0ecf85a45ae3e <SHA1> --project platehunt-game
   ```
   Without this, sign-in fails in the Play-installed app.
5. Store listing: short description, screenshots (phone), 512×512 icon, 1024×500 feature graphic.
6. App content:
   - Privacy policy: `https://platehunt-game.web.app/privacy`
   - Account deletion URL: `https://platehunt-game.web.app/delete-account`
   - Data safety: collects **name, email, user IDs** (account management, app functionality); data is encrypted
     in transit; users can request deletion; not shared with third parties.
   - Ads: none. Target audience: 13+.
7. New personal developer accounts must run a closed test (12+ testers for 14 days) before production access.

For each new release, bump `versionCode` (and `versionName`) in `app/build.gradle.kts`.
