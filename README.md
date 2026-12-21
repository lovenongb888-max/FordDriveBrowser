# Ford Drive Browser

Android Native Kotlin app for Ford Next-Gen Ranger 2025–2026 / SYNC 4A.

## Features
- Mobile browser using Android WebView with URL/search, back, home and refresh.
- Launch Google Maps and the official YouTube app.
- Dark blue automotive UI.
- GitHub Actions builds a debug APK artifact.

## Android Auto compatibility
This is a phone app, not an Android Auto-certified browser or video app. It does not project the WebView or YouTube video to SYNC 4A. Google Maps can continue normal Android Auto navigation with the phone screen off. YouTube video on the vehicle display depends on Google's supported categories, Android version and vehicle compatibility; this project does not bypass those restrictions.

## Build
Open in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then Build > Build APK(s).

Or open Actions > Build Ford Drive Browser APK > Run workflow. Download artifact FordDriveBrowser-debug after a successful run.
