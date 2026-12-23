# Cars46 — Android & iOS Mobile App

Fully live-synced Android & iOS wrapper for **https://cars46.in/** built with **Capacitor 7**.

## Features Included

- **100% Live Synced with `https://cars46.in/`** — Any update on the website instantly appears inside both Android and iOS apps.
- **No Website Footer** — The website footer (`<footer>`, `.c46-footer`, `.c46-footer-cta`, `.c46-footer-main`, `.c46-footer-bottom`, `#footer`, `.site-footer`, `[role="contentinfo"]`) is cleanly hidden via injected CSS + `MutationObserver` on both Android and iOS (while keeping the native-style mobile bottom tab navigation `.c46-app-bottom-nav`: Home, Buy, Sell, Wishlist, Profile).
- **Permanent Login System** — `cars46.in` issues a session cookie (`PHPSESSID`) without an expiry date. This app intercepts and persists all `cars46.in` cookies into native storage (`SharedPreferences` on Android, `UserDefaults` on iOS) with a 10-year `Max-Age` and restores them before loading the website on cold start. It also auto-checks the `Remember` checkbox on `/login-register.php`. Clicking **Logout** clears the saved session cookies cleanly.
  - *Backend Note:* For truly infinite login persistence across long periods of inactivity, ask your hosting/backend developer to increase PHP `session.gc_maxlifetime` on the server or issue a long-lived remember-me cookie.
- **Smooth & Fast Native Experience** — Hardware acceleration, edge-safe status/navigation bar styling (`#171717`), slim red loading progress bar (`#CC0000`), pull-to-refresh (iOS), offline retry screen (Android), double-tap back to exit (Android), and native external link handling for WhatsApp (`wa.me`), phone (`tel:`), email (`mailto:`), SMS (`sms:`), and Maps.
- **File / Photo Uploads** — Camera & gallery permissions configured for listing car photos and updating profile pictures.

## App Details

| Field | Value |
| --- | --- |
| App Name | `Cars46` |
| Package / Bundle ID | `in.cars46.app` |
| Version | `1.0.0` (versionCode `1`) |
| Theme / Brand Color | `#171717` / `#CC0000` |
| Min / Target Android SDK | `23` / `35` (Google Play ready) |

## Ready Build Outputs (Android)

After building, your Play Store files are located in `d:\HB\cars46\releases\`:

- **Signed Release APK** (direct phone install): `releases\Cars46-release.apk`
- **Signed Play Store AAB** (upload to Google Play Console): `releases\Cars46-release.aab`
- **Play Store 512×512 Icon**: `store-assets\playstore-icon-512x512.png`

### Release Keystore (KEEP SAFE!)

- File: `android\app\cars46-release.jks`
- Properties: `android\keystore.properties`
- Alias: `cars46`
- Back up this keystore file and passwords! Google Play requires the same signing key for all future app updates.

### Rebuild Android Later

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot"
$env:ANDROID_HOME = "D:\android\sdk"
cd d:\HB\cars46\android
.\gradlew.bat assembleRelease bundleRelease
```

## iOS App Store Project (`ios/`)

Apple requires **macOS + Xcode** to compile, code-sign, and upload `.ipa` files to App Store Connect (it cannot be compiled directly on Windows).

The complete, App Store-ready iOS Xcode project is prepared at `d:\HB\cars46\ios\`:

- Bundle ID: `in.cars46.app`
- `Info.plist` configured with display name `Cars46`, camera/photo library usage descriptions, `LSApplicationQueriesSchemes` (WhatsApp, tel, mailto, sms, maps), light status bar, and `ITSAppUsesNonExemptEncryption = false`
- `AppDelegate.swift` configured with permanent cookie persistence, footer removal `WKUserScript`, pull-to-refresh, swipe back/forward navigation, and external link handling
- `1024×1024` AppIcon & `2732×2732` Splash assets generated inside `ios/App/App/Assets.xcassets/`

### Steps to Build & Publish iOS `.ipa`

1. Copy this project folder (`d:\HB\cars46`) to a Mac (or connect a Git repo to **Codemagic** / **GitHub Actions macOS runner**).
2. Run:
   ```bash
   npm install
   npx cap sync ios
   cd ios/App && pod install
   open App.xcworkspace
   ```
3. In Xcode:
   - Select **App** target → **Signing & Capabilities** → choose your **Apple Developer Team**.
   - Confirm Bundle Identifier is `in.cars46.app`.
   - Choose **Any iOS Device (arm64)** as destination.
   - Click **Product → Archive** → **Distribute App → App Store Connect**.
