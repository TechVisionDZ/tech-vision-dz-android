# In-app updater — manual QA checklist

Scope: the install-permission round-trip, the typed installer decisions, the
`minimumVersionCode` floor, download resume/retry, mandatory gating and FCM
update hints. Follow every step on a physical device or emulator. These steps
intentionally happen only by hand — automated tests never perform a real
install.

Automated signals to confirm first:

- `.\gradlew.bat :app:testDebugUnitTest --tests "com.techvisiondz.app.core.update.*" --tests "com.techvisiondz.app.core.notification.NotificationPayloadTest"`
- `.\gradlew.bat :app:testDebugUnitTest --tests "com.techvisiondz.app.core.R8KeepRulesTest"`
- `.\gradlew.bat :buildSrc:test`
- `.\gradlew.bat :app:compileDebugAndroidTestKotlin` (instrumentation compiles;
  run `connectedDebugAndroidTest` only when a device/emulator is attached)
- `.\gradlew.bat :app:lintDebug`
- `.\gradlew.bat :app:verifyReleaseApk` (needs the production signing keystore)

## Setup

1. Install an older build with the same application id and signer
   (`versionCode` lower than the candidate release).
2. Build the candidate: `.\gradlew.bat :app:assembleRelease` (or install the
   debug APK for the non-signing paths).
3. Have a stale `update-manifest.json` available that points at the new APK, or
   rely on the pinned GitHub manifest once a real release exists.

## A. Fresh-install FileProvider wiring

1. Fresh-install the current build; open Settings → App updates.
2. "Check for updates" → new version offered → "Update now" → download →
   verification → "Ready to install". No console `SecurityException`.
3. Tap Install. The system package installer must open (unknown-apps granted on
   a fresh install flow or via Settings).

## B. Permission round-trip (the core regression)

Prerequisite: REQUEST_INSTALL_PACKAGES for TECH VISION DZ is DENIED.
On a fresh device, deny "Install unknown apps" under
Settings → Apps → TECH VISION DZ → Install unknown apps.

1. Offer the update, download to "Ready to install". Tap Install.
2. The status switches to "Installation permission required".
3. Tap "Open settings" → the "Install unknown apps" page for this package opens.
   (The primary button must launch Settings here, never call Install again.)
4. Toggle the permission ON; press Back to return to the app.
5. The state must return to "Ready to install" WITHOUT re-downloading
   (Network tab shows no second APK GET).
6. Tap Install → system installer opens.
7. Repeat but return from Settings WITHOUT granting: the state must stay on
   "Installation permission required".
8. From that same state, grant on a second visit and tap Install: the install
   must start directly (no re-download).

## C. "Too old to self-update" (below minimum)

1. Install a build with `versionCode` below the manifest's
   `minimumVersionCode` (for example a local build of an early version).
2. Point the manifest floor at 6 or above. "Check for updates".
3. Expect the distinct "can't update itself / install manually" error and that
   NO download starts (the below-minimum guard is at check time).
4. Confirm the mandatory gate is NOT shown solely because the device is offline.

## D. Staged APK lost (cache cleared)

1. Download to "Ready to install".
2. Clear the app's cache (or delete `cacheDir/updater`) from Settings.
3. Tap Install → expect the visible "downloaded update is no longer available"
   error, NOT a silent dismiss.
4. Same after the settings round-trip (grant while the APK is gone) → same error.

## E. No installer available

1. On a device/emulator with the package installer removed/disabled, tap
   Install → expect the "No app on this device can open the update" error, not
   a crash or a silent no-op.

## F. Pre-permission bootstrap (manual path)

1. Run a very old build that does not declare `REQUEST_INSTALL_PACKAGES`.
2. "Check for updates" must NOT crash and must show the manual-install guidance,
   confirming the `SecurityException` path is mapped.

## G. Download resume / retry

1. Start a download and cancel mid-way. Tap Download again: the Network tab
   should show a `Range` request (`206 Partial Content`) rather than restarting.
2. Kill/restart the app and start a fresh download; the partially downloaded
   transient file is cleaned up and the download restarts cleanly.
3. Corrupt the network or point at an unreachable host: expect a retryable
   network error, and Retry resumes/restarts without a crash.

## H. Mandatory policy

1. With `"mandatory": true` (or installed below `minimumVersionCode`) in the
   validated manifest, launch the app: the dedicated mandatory screen replaces
   the navigation graph; Back does not dismiss it.
2. Try a notification deep link while the gate is active: the gate still wins.
3. Put the device offline and relaunch: within the 30-day grace window the
   cached verified policy still enforces; outside it, only a normal failure /
   cached metadata is shown, never a lockout on a first launch.
4. Complete the install and return: the gate disappears only after the installed
   `versionCode` is read back as at least the offered version.

## I. Notification hints

1. Background check finds a release: at most one notification is posted, on the
   announcements channel, and tapping it opens the Update Center.
2. Re-run the check: no duplicate notification for the same release.
3. Disable the announcements category or notifications permission, let the
   background checker run, then re-enable: the release can still notify (it was
   not marked as notified while suppressed). Trigger the worker or wait for the
   next periodic run.
4. Send an article push and confirm it still opens the article (no regression).

## J. Localization

Repeat B with app language = العربية and = English. All four permission/install
states (permission required, install error, APK missing, too old) must render
correct RTL/LTR copy with no missing-string placeholders.

## K. Release gate

1. `.\gradlew.bat :app:verifyReleaseApk` on a fully signed release build must
   pass and log a "FileProvider config: ... ok" line.
2. Confirm the generated `update-manifest.json` contains exactly
   `"minimumVersionCode": 6` and the CI validation rejects any other floor.
3. Confirm the release workflow rejects a `versionCode` that is not greater than
   the previous published manifest.

## L. Release startup after R8 shrinking (v1.2.18)

1. Build and install the shrunk release (`assembleRelease`) on a device or
   emulator, then launch it. It must reach the main screen; v1.2.17 crashed here
   in `androidx.startup.InitializationProvider` with
   `NoSuchMethodException: androidx.work.impl.WorkDatabase_Impl.<init> []`.
2. `adb logcat -b crash` must be empty and `adb logcat -d | grep -c
   "FATAL EXCEPTION"` must stay `0`.
3. Confirm `FirebaseInitProvider: FirebaseApp initialization successful` and
   `WorkManager with default configuration` appear, and that `grep -c "Invalid
   component registrar"` is `0`.
4. In `app/build/outputs/mapping/release/usage.txt`, the
   `androidx.work.impl.WorkDatabase_Impl:` block must not list a removed
   `<init>()`; the Firebase Ktx registrar constructors must not be listed
   either.
5. Put the device in airplane mode and relaunch: startup must still succeed
   (Firebase is optional), and the Update Center must report a normal
   network/offline state rather than crashing.

## Do not do

- Never perform a real install from automated tests.
- Never publish/commit from this checklist run without explicit approval.
