# Video readiness and safe playback policy

## Target vehicle
Ford Next-Gen Ranger Sport 2025 with SYNC 4A and wireless Android Auto. The owner's real-vehicle test did not show the Android Auto setting "Parked video playback available", and SYNC 4A has no native YouTube app/menu.

## SYNC 4A Edition (phone app)
- Android Auto does not expose a trustworthy gear selector / vehicle speed signal to an ordinary phone app. The app MUST NOT infer Park from the phone screen, GPS speed, Bluetooth connection, a user toggle, or the presence of an Android Auto media widget.
- Video projection is disabled unless Google and the specific vehicle officially expose parked-video support. The phone app may open YouTube on the phone; audio routing/background playback is controlled by YouTube and Android Auto.
- When motion is unknown, fail closed: do not project or advertise video as available.
- When moving, use only a legitimate media session/provider that supports audio-only background playback. Do not keep a video surface visible, spoof vehicle state, or bypass the car's restrictions.

## Automotive Edition (genuine Android Automotive OS only)
- This APK is a separate AAOS target and is not installable as a SYNC 4A Android Auto app.
- Parked-app eligibility and driving restrictions must be enforced by the vehicle's Android for Cars platform and its approved Car UX APIs. Do not declare an activity distraction-optimized.
- This prototype does not hold privileged vehicle-signal permissions. Until a vehicle/OEM provides a documented trusted parked/moving signal and the app is approved for the relevant parked-app category, video readiness remains UNKNOWN and video must remain blocked.
- Audio-only continuation while moving requires a supported media-session/audio implementation and platform approval; it is not implemented by hiding a WebView.

## Current readiness result
- Phone OS: check Android 17+ at runtime, but OS version alone does not establish vehicle compatibility.
- Ford SYNC 4A Ranger Sport: not confirmed compatible; user's vehicle setting is absent.
- Vehicle motion signal in phone edition: unavailable.
- Effective decision for this vehicle: BLOCKED for in-car video; audio playback may continue only through an officially supported media app/provider.

## Verification checklist
1. Pair the actual phone to the actual vehicle and inspect Android Auto settings for "Parked video playback available".
2. Confirm the option appears for that exact vehicle and market before enabling any in-car video path.
3. Verify platform behavior in Park and Drive using approved test vehicles/emulators. Never simulate or spoof gear/speed.
4. Confirm that moving state removes video and that any continued playback is audio-only through an approved media session.
5. Build and test both APK variants independently. A successful APK build does not prove SYNC 4A video compatibility.
