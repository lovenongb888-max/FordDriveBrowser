# Ford Drive Browser — Dual Edition Development Plan

## Project decision

Maintain two independent targets while keeping the Ford Ranger SYNC 4A hardware and firmware unchanged:

1. **SYNC 4A Edition** — phone app paired with the existing Ford SYNC 4A through Android Auto. The app remains a mobile browser and launcher for supported phone apps. It does not claim that its WebView or YouTube video is projected to the vehicle display.
2. **Automotive Edition** — a separate Android Automotive OS (AAOS) build for genuine AAOS devices/emulators. It is not an installable upgrade for SYNC 4A and cannot convert SYNC 4A into AAOS.

## Platform facts and release gates

Based on the Android for Cars parked-app guidance reviewed on 2026-12-22:

- Android Auto and AAOS are separate platforms. Android Auto runs app code on the phone and projects supported experiences; AAOS runs Android in the vehicle.
- Parked browser apps are currently **AAOS beta** and are **not supported on Android Auto**.
- Parked video apps are generally available on AAOS and **not supported on Android Auto**.
- AAOS browser beta distribution is limited to internal/closed testing unless accepted into the applicable early-access program.
- The app must not be usable as a parked browser while driving. Never mark a parked activity as distraction optimized or bypass the vehicle's UX restrictions.
- SYNC 4A hardware, firmware, wiring and factory display remain untouched.

Official references:
- https://developer.android.com/agents/skills/cars/android-for-cars-parked-apps/skill
- https://developer.android.com/docs/quality-guidelines/car-app-quality
- https://developer.android.com/training/cars/parked

## Workstreams

### A. SYNC 4A Edition (existing :app)

- Preserve the current phone browser, compact responsive header, URL/search field, back/forward/home/reload controls and quick-launch buttons.
- Preserve Google Maps navigation through Android Auto; do not take over Maps navigation or prevent phone screen-off behavior.
- Keep YouTube as a phone-side launch action only unless Google/Ford expose a supported vehicle experience.
- Make the UI explicit about which features run on the phone versus the SYNC screen.
- Test with the actual Ranger, wireless Android Auto, and Android Auto Desktop Head Unit (DHU) where applicable.

### B. Automotive Edition (new isolated AAOS target)

- Create a separate application module/package and application ID; do not add AAOS-only manifest declarations to the phone/SYNC target.
- Start with a parked-browser prototype for AAOS emulator/internal testing only.
- Declare the browser category using APP_BROWSER in the exported MAIN activity intent filter.
- Declare automotive hardware as optional for multi-form-factor distribution; do not add CAR_LAUNCHER to an AAOS-only target.
- Provide explicit back/close navigation, handle system bars/insets and fixed display orientation, and preserve state across display/configuration changes.
- Protect saved passwords/payment data behind a profile lock; do not sync sensitive browser data to the car without authentication and an on-screen disclosure.
- Integrate vehicle UX restriction handling and pause/disable browser interaction when driving restrictions apply. Do not infer safety state from GPS, speed guesses, or gear signals outside approved APIs.
- Keep the AAOS target separate from SYNC 4A Edition. Do not promise installation on the Ford factory head unit.

### C. Shared engineering

- Share only platform-neutral browser logic and design tokens where practical.
- Keep platform manifests, entry points, application IDs, release tracks and tests separate.
- Add CI jobs for phone APK and AAOS APK/emulator validation independently.
- Do not merge AAOS-specific changes into the SYNC 4A phone manifest.

## Milestones and acceptance criteria

1. **Foundation (this branch):** document platform split, safety boundary, workstreams and test matrix.
2. **SYNC 4A hardening:** build/install current APK; verify compact and large screens; verify Android Auto Maps continues with phone screen off; verify no claims that browser/YouTube appears on SYNC.
3. **AAOS prototype:** add isolated module and parked-browser entry point; build successfully; run on Android Automotive OS emulator.
4. **Safety and privacy:** verify browser is blocked while driving, no parked video/browser playback while moving, back/close works, insets are respected, and sensitive data is protected.
5. **Compatibility review:** test on supported AAOS emulator/device and complete applicable Google car quality checklist.
6. **Distribution:** keep AAOS browser beta in internal/closed testing unless accepted into the early-access program. Public production release is not assumed.

## Explicit non-goals

- No modification, rooting, reflashing, or replacement of Ford SYNC 4A.
- No attempt to turn Android Auto into AAOS.
- No video/browser projection hacks, safety-interlock bypasses, hidden APIs, or driving-time video.
- No claim that the user's Ranger supports AAOS apps merely because Android Auto reports parked-video capability.

## Current baseline

- Repository: https://github.com/lovenongb888-max/FordDriveBrowser
- Existing phone APK workflow: Build Ford Drive Browser APK.
- Last verified phone build before this branch: commit c5956a405f2b3ea967eb29798b381ffd229e18e9; GitHub Actions run 50930608613 succeeded.
- The successful build is not a substitute for on-device or in-vehicle testing.
