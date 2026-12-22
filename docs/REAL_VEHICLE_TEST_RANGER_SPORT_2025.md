# Real-vehicle test report — Ford Ranger Sport 2025 4x2

Test record date: 2026-12-22  
Reference vehicle: Ford Next-Gen Ranger Sport, model year 2025, 4x2, SYNC 4A  
Connection: Wireless Android Auto  
Scope: User-reported observations; this is not a Ford engineering certification.

## Observed results

- The YouTube icon is visible in the lower Android Auto app/taskbar area, on the same general screen where Google Maps is available.
- The vehicle was stationary and in Park when YouTube was selected.
- Selecting YouTube on the vehicle display did not launch video playback on the SYNC screen.
- The display prompted the user to open the YouTube video on the phone.
- After opening YouTube on the phone, audio could be heard through the vehicle speakers, while the video remained on the phone.
- In Android Auto settings, while connected to this vehicle, the user did not see the indicator “Parked video playback available”.

## Interpretation and limits

1. The YouTube icon and audio routing do not prove that Android Auto video projection is enabled. The observed behavior is consistent with phone-side YouTube playback with audio routed to the vehicle.
2. Google's current Android Auto Help page says parked video requires Android 17 or later and a selected compatible vehicle. Its current brand list names selected vehicles from Genesis, Hyundai, Kia, Nissan, Renault/Alpine, and Volvo; it does not currently name Ford. Google also says availability varies by car and region. The missing parked-video indicator in this vehicle's connected Android Auto settings is the most directly relevant user-side compatibility check.
3. Ford separately advertises YouTube video on the center display for selected SYNC 4/4A-equipped vehicles through Ford connectivity services. That is a distinct in-vehicle feature and must not be confused with projecting the phone's YouTube app through Android Auto. Ford's general availability statement does not establish that this Thailand-market Ranger Sport is equipped or subscribed.
4. Ford Thailand's SYNC 4A Android Auto guidance describes phone integration for calls, messages and music; it does not establish YouTube video support for this specific trim/market.

## Engineering decision

### SYNC 4A Edition (:app)
- Keep the current browser on the phone.
- Keep YouTube as an explicit phone-side launch action, with a clear explanation that video is not currently projected to this test vehicle.
- Keep Google Maps as a supported Android Auto navigation handoff; verify navigation continues after the phone display is turned off.
- Do not add projection hacks, hidden APIs, fake vehicle state, gear/speed spoofing, or safety-interlock bypasses.
- Do not add a dummy Android Auto media service merely to force an app icon into the car UI. A media integration is appropriate only if the product actually provides lawful audio content/playback and meets Android Auto media-app requirements.

### Automotive Edition (:automotive)
- Continue as a separate genuine Android Automotive OS target for emulator/device testing.
- Do not represent this APK as installable on Ford SYNC 4A. SYNC 4A is not Android Automotive OS.
- Keep browser/video interactions subject to the AAOS parked-app policy and vehicle UX restrictions.

## Next verification steps

1. On the vehicle's native SYNC home screen (not the Android Auto taskbar), check whether Ford's own Apps/Entertainment area contains a built-in YouTube or video-streaming app.
2. In the FordPass/Ford app or with a Ford dealer, verify whether this exact Thailand-market VIN/trim has an active vehicle modem and any applicable connected-services entitlement for parked video. Do not assume a service advertised for selected vehicles/markets applies to this Ranger.
3. Record the SYNC software version from Settings > General > About SYNC (menu wording may vary), and check for official updates through Ford.
4. Keep Android Auto video marked unsupported for this vehicle unless the connected Android Auto settings show “Parked video playback available” and an actual parked playback test succeeds.
5. Run the current SYNC 4A and AAOS debug builds through their separate test plans. A successful CI build does not constitute an in-car compatibility test.

## References reviewed

- Google Android Auto Help — Watch videos on Android Auto: https://support.google.com/androidauto/answer/19093605
- Ford Thailand — Activate/disable Android Auto using SYNC 4A: https://www.ford.co.th/en/support/how-tos/sync/getting-started-with-sync/how-do-i-activatedisable-android-auto-using-sync-4a
- Ford — Premium Connectivity and selected SYNC 4/4A features: https://www.ford.com/technology/connected-services/ford-premium-connectivity/
