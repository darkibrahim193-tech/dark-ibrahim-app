# DARK IBRAHIM — Android App v1.0.0

**DARK IBRAHIM — Bug Bounty Hunter & Cyber Security Expert**
**WE DEFEND, NOT DESTROY**

| Item | Value |
|---|---|
| App name | DARK IBRAHIM |
| Package ID | `com.darkibrahim.app` |
| Version | 1.0.0 (versionCode 1) |
| Official website | https://darkibrahim193-tech.github.io/ |
| Theme | Matte Black `#0a0a0b` · Blood Red `#dc2626` |
| Tech | Capacitor 9.2.0 · Android (min API 26) · PWA |

বাংলা নির্দেশিকা: [README.bn.md](README.bn.md)

## How automatic website updates work

The installed APK loads the **live website** from GitHub Pages
(`server.url` in `capacitor.config.json`). The website is the single
source of truth — nothing of the site content is frozen inside the APK.

So when the website is updated on GitHub, the app shows the new version
automatically:

- HTML, CSS, JavaScript, new sections, content and bug fixes all appear.
- No new APK download or reinstall is needed.
- Pull down on the page to force-refresh (bypasses the cache).
- If the app was in the background for 30+ minutes, it refreshes once
  when reopened. It never reloads while you are reading.
- GitHub Pages itself may cache a page for a few minutes after a push;
  pull-to-refresh gets the newest copy immediately.

**A new APK is only needed when native things change**: app icon, splash
screen, package ID, permissions, Capacitor plugins, or native Android
code in `android/`.

## Features

- Live remote website with restricted navigation: only
  `darkibrahim193-tech.github.io` opens inside the app. GitHub, Telegram
  and every other external link open in the system browser.
- Professional splash screen and app icon generated from `assets/logo.webp`.
- Dark status bar and navigation bar, portrait orientation, safe-area and
  keyboard (`adjustResize`) handling.
- Android back button: goes back in the site, exits at the start page.
- Pull-to-refresh (red spinner), only from the top of the page.
- Offline support: branded offline page with a Retry button, automatic
  recovery when the internet returns, never a blank screen. The last
  loaded page stays available from cache where the browser allows it.
- PWA files for the website in `website-pwa/` (manifest, service worker,
  offline page, 192/512 + maskable icons). The service worker is
  network-first for HTML, so it can never block a website update, and it
  never caches PDF guides.
- Security: HTTPS only, cleartext blocked (`usesCleartextTraffic=false`
  plus a network security config), mixed content blocked, Safe Browsing
  on, file/content access off, geolocation off, WebView debugging off,
  no hardcoded secrets, only `INTERNET` + `ACCESS_NETWORK_STATE`
  permissions.

## Project structure

```
dark-ibrahim-app/
├── capacitor.config.json        # app id, live website URL, plugins
├── package.json / package-lock.json
├── www/                         # local shell: loading + offline page
│   ├── index.html
│   └── offline.html
├── website-pwa/                 # copy into the WEBSITE repo root (once)
│   ├── manifest.json
│   ├── service-worker.js
│   ├── pwa-register.js
│   ├── offline.html
│   ├── HEAD-SNIPPET.html        # lines to paste into website <head>
│   └── icons/                   # 192, 512, maskable, apple-touch
├── assets/                      # logo.webp, icon.png, splash.png sources
├── android/                     # native Capacitor Android project
│   └── app/src/main/java/com/darkibrahim/app/MainActivity.java
├── scripts/                     # verify.mjs + generate-icons.py (CI icons)
└── .github/workflows/
    ├── build-apk.yml            # debug APK (push to main / manual)
    └── build-release.yml        # optional signed release APK (manual)
```

## Build the APK with GitHub Actions (phone only)

1. Create a new GitHub repository, for example `dark-ibrahim-app`
   (public or private — Actions works on both).
2. Upload this project: on github.com (mobile browser, Desktop site
   mode helps) open the repo → **Add file → Upload files** → select the
   extracted project files/folders → **Commit changes**.
   Do not upload `node_modules/` if present; it is gitignored.
3. Open the **Actions** tab. If GitHub asks, enable workflows.
4. Run **Build Android APK (Debug)** → **Run workflow** (it also runs
   automatically on pushes to `main` that touch the app).
5. Wait for the green tick, open the finished run, and download the
   artifact **DARK-IBRAHIM-v1.0.0-debug-apk** from the bottom.
6. Unzip it on the phone and install `DARK-IBRAHIM-v1.0.0-debug.apk`.
   Android may ask to allow installs from your browser/file manager —
   allow it for this install.

GitHub Pages for the website stays exactly as it is now
(`darkibrahim193-tech.github.io`); this app repo does not need Pages.
If you ever recreate the website repo: Settings → Pages → Deploy from a
branch → `main` / root.

## Add the PWA to the website (one time, optional but recommended)

1. Copy everything inside `website-pwa/` into the **root of the website
   repository**, keeping the `icons/` folder.
2. Paste the lines from `website-pwa/HEAD-SNIPPET.html` inside the
   `<head>` of the website `index.html`.
3. Commit. Nothing else on the website changes — no section, text or
   feature is touched. Visitors can then install the site as a PWA, and
   the service worker gives an offline fallback.

## Signed release APK (optional)

1. Create a keystore once (on any computer with a JDK):
   `keytool -genkeypair -v -keystore release.keystore -alias darkibrahim -keyalg RSA -keysize 2048 -validity 10000`
   Keep this file and its passwords safe and private — losing it means
   you can never update the same app identity again.
2. Base64-encode it: `base64 -w0 release.keystore`
3. In the app repo: Settings → Secrets and variables → Actions → add
   `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
4. Actions → **Build Signed Release APK** → Run workflow → download the
   `DARK-IBRAHIM-v1.0.0-release-apk` artifact.

The keystore is decoded only inside the CI runner and deleted after the
build. Never commit a keystore or password to git.

## Local development (optional, needs a computer)

Requirements: Node.js 24+, JDK 21, Android SDK platform 37.

```bash
npm ci
npm run verify
npx cap sync android
cd android && ./gradlew assembleDebug
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```

## Offline limitations (honest list)

- First launch needs internet: the app is a live-website shell, so with
  no connection and no cache it shows the branded offline page.
- Offline, only pages/assets already cached by the WebView/service
  worker can reopen; fresh content always needs a connection.
- PDF guides are intentionally never cached.
- External services (GitHub, Telegram, fonts, counters) need internet
  and open outside the app where they are links.

## Known limitations

- Capacitor documents `server.url` as a development/live-reload option
  rather than a production pattern. It is used here deliberately,
  because automatic live-website updates are the top requirement; the
  trade-off is that the app depends on the website being reachable and
  that app stores may treat a pure website wrapper strictly (Google
  Play minimum-functionality policy) if you ever publish there. For
  direct APK sharing it works as designed.
- The debug APK is signed with the standard Android debug key: fine for
  personal use and sharing, not for Play Store. Use the signed release
  workflow for a permanent signing identity. Note: a debug-signed and a
  release-signed build cannot update each other; uninstall first when
  switching.
