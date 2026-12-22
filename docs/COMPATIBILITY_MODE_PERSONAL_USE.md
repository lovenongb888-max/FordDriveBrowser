# Compatibility Mode — personal-use implementation

This feature is intended for the owner's personal Ford Ranger SYNC 4A setup. It is not a commercial product requirement.

## SYNC 4A Edition

- Adds a Compatibility Mode entry in the browser quick actions.
- Reports the real current limitation: the phone app has no trusted Android Auto API for the Ranger's P/D gear state.
- Reports video projection as NOT CONFIRMED / BLOCKED for the tested Ranger Sport 2025 because the vehicle has no native YouTube menu and the Android Auto setting "Parked video playback available" was not present during the owner's test.
- Does not create a fake Android Auto app, media widget, projection service, gear signal, or speed signal.
- Audio continues only through the source app / a legitimate Android media session that supports background audio. This UI does not claim to convert arbitrary WebView video into audio-only playback.

## Automotive Edition

- Adds a Compatibility Mode / Video Readiness status panel to the genuine Android Automotive OS browser prototype.
- The app does not acquire privileged vehicle signals. A trusted OEM parked signal and platform-approved parked-video capability are required before video can be enabled.
- Until both are available, video remains BLOCKED. Platform UX restrictions remain authoritative while driving.
- This target is not an Android Auto app and cannot be installed as an app on Ford SYNC 4A.

## State model

| Condition | Video | Audio |
|---|---|---|
| Trusted parked state + platform video support | Eligible for platform-approved video | Allowed |
| Moving state | Blocked | Only approved background media session |
| Unknown state / missing capability | Blocked | Only approved background media session |

## Personal vehicle acceptance checks

1. Install SYNC 4A Edition on the owner's phone.
2. Pair wireless Android Auto with the 2025 Ranger Sport.
3. Confirm Compatibility Mode reports UNKNOWN / BLOCKED rather than falsely claiming video support.
4. Confirm Google Maps remains usable through Android Auto and phone screen-off behavior is unchanged.
5. Test audio with an app that officially supports background playback.
6. Test Automotive Edition only on a genuine AAOS emulator/device; it is not a SYNC 4A APK.

A successful build validates packaging and compilation only. It does not establish that the Ford head unit supports video projection.
