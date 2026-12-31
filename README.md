<div align="center">

# PlateHunt

**Spot licence plates from other countries while you travel, and collect them all with friends.**

![web app](https://img.shields.io/badge/web%20app-no%20build%20step-1f5bd8) ![works offline](https://img.shields.io/badge/works-offline-2ba84a) ![Firebase: sync](https://img.shields.io/badge/Firebase-sync-f5820d)

[**Open PlateHunt**](https://horizonrl.github.io/PlateHunt/)

<img src="docs/media/demo.gif" width="300" alt="Starting a trip, spotting a Turkish plate, a new country celebration, then the trip list and summary">

</div>

## Features

- **Trips:** each trip collects unique countries, by the letters on the plate (`D`, `NL`, `CH`…).
- **Fast search** by plate code or country name, including local names (`deutsch`, `osterreich`, `Holland`, `GB`).
- **Distances:** set the trip's country to see how far each plate is from home, capital to capital.
- **Celebration** when a country is new across all your trips.
- **Summary:** unique countries, best trip, average per trip, farthest plate and your Europe collection.
- **Hunt together:** share a 6-letter code or a link, and everyone's plates appear live.
- **Works without signal** after the first visit, and syncs when you're back online.
- Light, dark or automatic theme. On a phone, use "Add to Home Screen" to install it.

## Screenshots

<img src="docs/media/trips.png" width="200" alt="The list of trips"> <img src="docs/media/trip.png" width="200" alt="A trip, sorted by distance"> <img src="docs/media/new-country.png" width="200" alt="New country celebration"> <img src="docs/media/summary.png" width="200" alt="Summary of all trips">

## Run it locally

You need Node.js 22 or newer, the [Firebase CLI](https://firebase.google.com/docs/cli), Java (for the emulators) and any static web server.

```sh
npm run emulators
python -m http.server 4173 --bind 127.0.0.1
```

Open http://127.0.0.1:4173. On that address the app uses the local emulators, never real data.

## Test

```sh
npm test
npm --prefix rules-test install
npm run test:rules
```

The first command tests search, distances and statistics. The last one tests the database security rules.

## Code

| Path | What |
|---|---|
| `js/app.js` | Screens, dialogs and actions |
| `js/store.js` | Google sign-in and trips in Firestore |
| `js/countries.js`, `js/stats.js` | Plate codes, search, distances and statistics |
| `sw.js` | Offline support. Raise the version in `CACHE` when you change a flag |
| `firestore.rules` | Who can read and change a trip |

## Deploy

GitHub Pages serves the `main` branch as it is, so a push publishes the app. Deploy changed rules with
`firebase deploy --only firestore`.

The Firebase project is `platehunt-game`. A new web address must be added there under
*Authentication → Settings → Authorized domains*, or Google sign-in refuses it.

## Credits

Flags: [flag-icons](https://github.com/lipis/flag-icons), MIT licence (`flags/LICENSE`).
