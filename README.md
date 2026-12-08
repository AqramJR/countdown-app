# Countdown — Website + Android App + Widget

A simple countdown to a chosen date. It runs as a mobile/desktop website, as a
native Android app (Kotlin), and as a home-screen widget.

- **Live site:** https://countdownapp-d6db8.web.app
- **Current target date:** read from `public/config.json` (served by Firebase Hosting)
- **Android download:** https://countdownapp-d6db8.web.app/download/countdown-app.zip
  (saved as `countdown-app.apk`)

## Features

| Feature | Details |
| --- | --- |
| 18 display formats | Years / months / weeks / days / hours / minutes / seconds, and pairs: years+months, months+weeks, weeks+days, days+hours, hours+minutes, minutes+seconds, plus full chains down to seconds: years→seconds, months→seconds, weeks→seconds, days→seconds, hours→seconds |
| Copy button | Copies ready-to-paste text using its own copy format, independent of the display format (with a live preview in Settings) |
| 6 languages | English (default) · العربية · Español · Deutsch · 日本語 · 中文 — automatic RTL for Arabic |
| 6 themes | Midnight · Aurora · Sunset · Nord · Daylight · Sakura (two light themes) |
| Animated background | 5 patterns that fill the screen as the countdown reaches zero: dots · bars · ring · sparkles · water — one mark per unit (second / minute / hour / day) with no scaling, even at millions of marks |
| Per-device preferences | Everything above is stored locally: `localStorage` on the web, `SharedPreferences` on Android |

## Project layout

| Folder | Description |
| --- | --- |
| `src/` | Vite + React + PWA site (offline-capable, installable on mobile) |
| `public/config.json` | Target date and title — the single source of data |
| `android/` | Native Android app + widget (Kotlin, no Flutter) |
| `tools/` | Date-helper and icon-generation scripts |

## Changing the date

### From the app (easiest)

Gear icon ⚙️ at the top → **Settings**:

| Option | What it does |
| --- | --- |
| Change target date | Calendar picker (applies immediately to the counter and the widget) |
| Display format | The 18 ways of calculating and showing the remaining time |
| Copy format | The format used by the Copy button |
| Language | 6 languages; switching reloads the UI and refreshes the widget |
| Theme | 6 palettes applied to the screen and the widget |
| Background | Visual fill style: off · dots · bars · ring · sparkles · water |
| Add a point every | Unit that adds one mark: second · minute · hour · day |
| Use default date | Restores the date published on the site |

All of these settings are stored on the device only.

### From the website

Gear icon ⚙️ at the top of the page → the same options (date, display format,
copy format, language, theme, background, mark unit) → **Save**
(stored in the browser on that device).

### From a computer (applies to everyone)

```bash
npm run set-date -- "2027-08-25"                 # midnight, 25 August
npm run set-date -- "2027-08-25 09:30"           # with a specific time
npm run set-date -- "2027-08-25" --deploy        # update and deploy immediately
```

After deploying, the site picks the new date up within a minute, the app on
launch, and the widget every 15 minutes.

### Restoring the published date

In the app or site settings choose **Use default date**.

Supported fields in `config.json`:

```json
{
  "title": "Visible title",
  "subtitle": "Supporting line",
  "targetDate": "2027-01-01T00:00:00+02:00",
  "startDate": "2026-10-01T00:00:00+02:00",
  "updatedAt": "2026-10-28T00:00:00+02:00"
}
```

`startDate` is optional and is used for the progress fill.

## Website

```bash
npm install
npm run dev      # development
npm run build    # build to dist/
npm run deploy   # build + deploy to Firebase Hosting
```

## Android app

### Install from the website (easiest)

The **Install** button under the counter downloads the published APK:

```
https://countdownapp-d6db8.web.app/download/countdown-app.zip
```

> **Why `.zip`?** The free Firebase plan (Spark) rejects executable uploads
> (`.apk`). The same bytes are published under a neutral name, and the site
> serves them to the phone as `countdown-app.apk` via `Content-Disposition`,
> so it installs directly with no unzip step.

`tools\build-apk.ps1` copies the APK to `public/download/countdown-app.zip`
after every build, so publishing is just:

```powershell
npm run deploy
```

### Cloud build (nothing installed locally)

`.github/workflows/android.yml` builds the APK on GitHub Actions:

1. Push the project to GitHub.
2. Open the **Actions** tab and run **Build Android APK**.
3. Download the `countdown-debug-apk` artifact (`app-debug.apk`).
4. Copy it to the phone and install (allow "install from unknown sources").

### Local build (optional; needs Android SDK + JDK 17)

```powershell
powershell -ExecutionPolicy Bypass -File tools\build-apk.ps1
```

Output: `artifacts/countdown-app-debug.apk`.

Or manually:

```bash
cd android
gradle assembleDebug
# output: app/build/outputs/apk/debug/app-debug.apk
```

### Adding the widget

After installing: long-press the home screen → **Widgets** → **Countdown**.
The widget shows the time using the same **display format**, **language** and
**theme** chosen in the app (RTL layout for Arabic), refreshes every 15 minutes
and when the app opens. Tap it to open the counter.

## Technical notes

- **No database:** enabling the default Firestore instance on this project
  requires billing (a bank card), so data is read from a JSON file hosted on
  Firebase Hosting — same result, no cost. If billing is enabled later, it can
  be migrated to Firestore.
- The app caches the last successful configuration locally, so it works offline
  and still shows correct data.
- The background counter is exact: one mark per unit. Above tens of thousands of
  marks (a year of seconds is 31,536,000) the site/app draws a dense dot field
  on Canvas instead of DOM nodes, so it never freezes and never divides the count.
- `android/app` has no `google-services.json` because it does not use the
  Firebase SDK yet.
- The app's counter card is frosted glass: it samples the animated background
  behind it, blurs it and paints that as glass, keeping the numbers readable over
  dots or water. The settings dialog is built entirely from the active theme
  colours (it does not trust the light platform theme), so no row can end up
  invisible.
