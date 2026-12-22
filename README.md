# Ford Drive Browser

Android Native Kotlin app for Ford Next-Gen Ranger 2025–2026 / SYNC 4A, with a planned separate Android Automotive OS (AAOS) edition.

## Editions

- **SYNC 4A Edition (:app)** — phone browser and supported phone-app shortcuts. Google Maps can use normal Android Auto navigation, including operation with the phone screen off. The app does not project its WebView or YouTube video to SYNC 4A.
- **Automotive Edition (planned isolated AAOS target)** — a separate parked-browser build for genuine Android Automotive OS devices/emulators. It is not an upgrade or conversion for the Ford SYNC 4A factory system.

See [docs/DUAL_EDITION_PLAN.md](docs/DUAL_EDITION_PLAN.md) for the platform split, milestones, safety boundaries and release gates.

## Android for Cars compatibility

Android Auto and Android Automotive OS are separate platforms. According to the Android parked-app guidance reviewed on 2026-12-22, parked browsers are in beta on AAOS and are unsupported on Android Auto; parked video apps are generally available on AAOS and unsupported on Android Auto. AAOS browser distribution is therefore restricted to eligible testing tracks/early-access approval. The project will not bypass driving restrictions or modify Ford SYNC 4A.

## Current phone app features

- Mobile browser using Android WebView with URL/search, back, home and refresh.
- Launch Google Maps and the official YouTube app on the phone.
- Dark blue automotive UI.
- GitHub Actions builds a debug APK artifact.

## Build the current SYNC 4A Edition

Open in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then Build > Build APK(s).

Or open Actions > Build Ford Drive Browser APK > Run workflow. Download artifact FordDriveBrowser-debug after a successful run.

## Safety and testing

- Test Android Auto navigation in the actual vehicle; the user's reported Maps screen-off test is a positive baseline, not a guarantee for every software update.
- Browser and video features intended for AAOS must be blocked while driving according to vehicle UX restrictions.
- Never treat the Android Auto setting “Parked video playback available” as proof that arbitrary third-party apps can appear on SYNC 4A.
- No rooting, reflashing, wiring changes, projection hacks, hidden APIs or safety-interlock bypasses.
