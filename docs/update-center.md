# Smart Update Center

The app updates itself from **GitHub Releases only**. Version, notes, APK URL,
SHA-256 and the mandatory policy are read from release metadata at runtime; no
version or APK URL is hardcoded in the app. No GitHub credential or service
account is shipped in the APK.

## Architecture

| Layer | File |
|---|---|
| Release/API models, policy, errors | `core/update/UpdateModels.kt` |
| GitHub Releases API client | `core/update/GitHubReleasesApi.kt` |
| Manifest parsing + validation | `core/update/UpdateManifestValidator.kt` |
| Repository (check, cache, throttle, grace) | `core/update/UpdateRepository.kt` |
| Persistence | `core/update/UpdatePreferences.kt` |
| Download (resume, progress) | `core/update/UpdateApkDownloader.kt` |
| APK verification | `core/update/UpdateApkVerifier.kt` |
| Official installer hand-off | `core/update/UpdateApkInstaller.kt` |
| HTTP/trust policy | `core/update/UpdateHttpClient.kt`, `UpdateHostPolicy.kt` |
| Manual checks, download state machine, post-install recheck | `feature/update/UpdateViewModel.kt` |
| Update Center + mandatory screen | `feature/update/UpdateCenterScreen.kt` |
| Notification hint | `core/update/UpdateNotifier.kt` |
| Background checks | `core/update/UpdateCheckWorker.kt` |

The build compiles in two public coordinates only
(`app/build.gradle.kts`): `GITHUB_REPOSITORY` (default
`TechVisionDZ/tech-vision-dz-android`, override with
`TECHVISION_GITHUB_REPOSITORY` in `local.properties` / `GITHUB_REPOSITORY` in
CI) and `GITHUB_API_BASE_URL = https://api.github.com`. The public release
certificate digest is compiled as `RELEASE_CERT_SHA256` and is the same digest
`verifyReleaseApk` requires.

## Authoritative metadata flow

1. `GET https://api.github.com/repos/<repo>/releases?per_page=20` (public,
   unauthenticated; `Accept`/`X-GitHub-Api-Version` headers set).
2. Ignore drafts and prereleases; scan the newest stable releases.
3. For the first release that contains an `update-manifest.json` asset, download
   that asset from `github.com` (redirects to
   `release-assets.githubusercontent.com`; every hop is re-validated).
4. Validate the manifest and cross-check it against the **same** GitHub Release:
   the `downloadUrl` must equal that release's APK asset URL, the
   `apkAssetName` must match the asset name, and the release tag must equal
   `versionName`.
5. Only a strictly newer `versionCode` is offered (no downgrades).

If the GitHub API is rate-limited, the pinned
`https://github.com/<repo>/releases/latest/download/update-manifest.json` asset
is used as a fallback. Rate-limit reset times are persisted so the app backs off
instead of polling.

## `update-manifest.json` contract

Produced by `.github/workflows/release.yml` from the **verified** APK:

```json
{
  "schemaVersion": 1,
  "versionCode": 29,
  "versionName": "1.2.18",
  "title": "TECH VISION DZ 1.2.18",
  "releaseDate": "2026-12-05T21:12:02Z",
  "downloadUrl": "https://github.com/TechVisionDZ/tech-vision-dz-android/releases/download/v1.2.18/app-release.apk",
  "apkAssetName": "app-release.apk",
  "sha256": "64 lowercase hex characters",
  "minimumVersionCode": 6,
  "mandatory": true,
  "releaseNotes": "optional; otherwise the GitHub release body is shown"
}
```

Validation rules (`UpdateManifestValidator`):

- `schemaVersion >= 1`, positive `versionCode`, non-blank `versionName`;
- exactly 64 hex chars for `sha256`;
- HTTPS `downloadUrl` on an exact trusted host;
- `0 <= minimumVersionCode <= versionCode`;
- when sourced from the API: APK URL, asset name and tag must match that release;
  otherwise the update is refused (hop-by-hop URL trust + hash are still
  enforced for the fallback asset).

## Mandatory policy

The workflow emits different values by trigger: an official tag-push release
always writes `"mandatory": true` (safety/data-loss fixes cannot be postponed),
while a `workflow_dispatch` dry run respects its `mandatory` input and never
publishes. The v1.2.18 manifest uses `"mandatory": true`.

`UpdatePolicy.of(release, installedVersionCode)` marks an update mandatory when
**either**:

- the release manifest sets `"mandatory": true` (security/data-loss fix), or
- `installedVersionCode < minimumVersionCode` (hard support floor).

Consequences:

- `TechVisionDzApp` renders `MandatoryUpdateScreen` **instead of** the whole
  navigation graph. There is no back button, dismiss action, or “later” button,
  so protected screens are unreachable at the entry level.
- The gate is only active for a **validated** release or the cached verified
  policy inside the offline grace window (30 days). A network/HTTP/parse failure
  alone can never create a mandatory state, which prevents a first-launch
  lockout while offline. A failure also never revokes a policy that was already
  confirmed earlier in the session.
- A cached policy older than the grace window is shown as unverified metadata
  only; it does not enforce.
- After the user returns from the installer, `onReturnedFromInstaller()` reads
  the **actually installed** package. Success is claimed only when the installed
  version is at least the offered `versionCode`.

`minimumVersionCode` is currently emitted as `6` (v1.1.3), the first release that
declared `REQUEST_INSTALL_PACKAGES` and the updater `FileProvider`.

## Download, verification, installation

Download (`OkHttpUpdateApkDownloader`):

- HTTPS + exact-host policy; redirects re-validated by a network interceptor;
- streams to `cacheDir/updater/tech-vision-dz-update.apk` (never external
  storage), reports progress;
- resumes with `Range` when a partial file exists (`206`); a server that ignores
  it restarts safely;
- cancellation keeps the partial file for retry; stale files are deleted;
- no silent install and no root/privileged path.

Verification (`AndroidUpdateApkVerifier`) aborts on any failure:

1. SHA-256 equals the manifest hash;
2. package id is `com.techvisiondz.app` (enforced constant);
3. APK `versionCode` equals the manifest and is strictly newer than installed;
4. `versionName` matches;
5. the APK signing block cryptographically verifies via **apksig**;
6. signers match the installed app signers and, in release builds, the pinned
   production certificate `RELEASE_CERT_SHA256`.

Installation (`AndroidUpdateApkInstaller`):

- only `Intent.ACTION_VIEW` with the system package installer;
- APK exposed read-only through `FileProvider` authority
  `${applicationId}.fileprovider`, narrowed to `cache-path/updater`;
- `REQUEST_INSTALL_PACKAGES` is declared; Android 8+ “Install unknown apps” is
  surfaced with a deep link to the per-package settings page;
- launch failure, unavailable installer, missing permission and missing APK are
  mapped to distinct errors; nothing is reported as installed before the
  post-return package check.

## Update Center UI

`feature/update/UpdateCenterScreen.kt` (Fluent 2, existing tokens/components):

- installed version/build and latest version/build;
- release date, mandatory/optional badge, What's New;
- status: idle/checking/available/up-to-date/downloading/verifying/ready/
  installing/permission/failed;
- determinate download percentage and verification lines;
- install, cancel, retry, “Later” (optional only), and permission settings;
- “showing cached verified metadata” notice when degraded;
- localized error messages for every `UpdateError` case.

The screen is reachable from **Settings → App updates** and from update
notifications.

## Background checks

- One startup check from `TechVisionDzApp` (`force = false`).
- `UpdateWorkScheduler` enqueues a unique periodic `UpdateCheckWorker` every 12
  hours with `NetworkType.CONNECTED`, exponential backoff and the OS minimum
  interval. `KEEP` avoids duplicate chains.
- The repository throttles automatic checks to **6 hours** and persists the last
  check, rate-limit reset and verified manifest. Manual checks bypass throttling.
- Cached manifests are re-validated on every read; the app never trusts an
  unparsable cache.
- The worker only notifies. It never downloads or installs.
- Periodic checks run through AndroidX WorkManager, which initializes from
  `androidx.startup.InitializationProvider`. Release builds therefore keep the
  constructors of generated Room databases (`-keep class * extends
  androidx.room.RoomDatabase { <init>(); }` in
  `app/src/main/keepRules/rules.keep`); without the rule, R8 shrinking removed
  `androidx.work.impl.WorkDatabase_Impl.<init>()` and crashed v1.2.17 at
  startup before any update check could run. v1.2.18 ships the rule.

## FCM integration

The existing Firebase project (`tech-vision-dz-46d6c`), token, service and
channels are reused; no project, topic or channel is duplicated.

- The app already subscribes to topic `news`.
- Update pushes are **data-only** with
  `type=update`, `title`, `body`, `version_code`, `target_route=update_center`
  and optional `mandatory=true`.
- `NotificationPayload` routes update types to the existing
  `techvision_announcements_channel`, sets the Update Center deep link and reads
  `version_code`.
- `TechVisionMessagingService` deduplicates per release via
  `UpdatePreferences.notifiedVersionCode()`.
- Tapping the notification opens `DeepLinkTarget.UpdateCenter`; the root gate
  still wins when the policy is mandatory.
- The `mandatory` push field only changes wording. Enforcement always comes from
  validated GitHub metadata, never from a push payload.
- Article notifications and their payload fields are unchanged.
- Push is optional at startup: `MainActivity` wraps its FCM calls in
  `runCatching` and Firebase discovers its registrars reflectively (kept by
  `-keep class * implements com.google.firebase.components.ComponentRegistrar`),
  so an unavailable Firebase configuration is logged instead of preventing the
  app or the Update Center from working.

## GitHub Actions

`.github/workflows/release.yml` was extended, not replaced:

- the manifest now includes `schemaVersion`, `title`, `releaseDate`,
  `apkAssetName`, `mandatory` and `releaseNotes` (from
  `release-notes/<versionName>.md`, the dry-run input, or a generated body); the
  same text is used as the GitHub Release body;
- manifest self-validation checks the schema, ISO date, title, asset name,
  boolean mandatory flag, trusted URL, SHA-256 and version equality;
- `minimumVersionCode` remains the deliberate `6` floor;
- after publishing, an opt-in FCM step sends the data-only update message.

Required GitHub configuration (nothing is fabricated by the workflow):

| Name | Type | Required | Purpose |
|---|---|---|---|
| `FCM_SERVICE_ACCOUNT_JSON` | secret | for update pushes | Firebase service-account JSON for `tech-vision-dz-46d6c` |
| `FCM_PROJECT_ID` | repository variable | with the secret | `tech-vision-dz-46d6c` |
| `FCM_TOPIC` | repository variable | optional | defaults to `news` |
| `UPDATE_MANDATORY_VERSION_CODES` | repository variable | optional | comma-separated `versionCode`s whose releases are mandatory |

Without `FCM_SERVICE_ACCOUNT_JSON` the release still publishes; the workflow
emits an explicit notice and skips the push step. The in-app Update Center and
mandatory gate do not depend on FCM.

## Manual release process

1. Bump `versionCode`/`versionName` in `app/build.gradle.kts`, commit.
2. Optional: add `release-notes/<versionName>.md` with the full What's New text.
3. Optional: add the new `versionCode` to `UPDATE_MANDATORY_VERSION_CODES` if the
   release is a required security update.
4. Push tag `vX.Y.Z` matching `versionName`.
5. The workflow builds, signs, verifies, generates/validates the manifest and
   publishes the APK + manifest. Dry-run with `workflow_dispatch` first; it
   never publishes.
6. After install, the app re-checks the installed `versionCode` before reporting
   success.

## Testing

Automated (JVM):

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.techvisiondz.app.core.update.*" --tests "com.techvisiondz.app.core.notification.NotificationPayloadTest"
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebug
```

`UpdateRepositoryTest` covers throttling, offline grace, mandatory-by-minimum,
per-release mandatory, malformed metadata, network failure and rate limits.
`UpdateManifestValidatorTest` covers hash/URL/tag/asset cross-checks.
`UpdateModelsTest` covers policy, host trust and SHA-256 rules.
`UpdateApkVerifierRulesTest` covers package/version/downgrade and signature
comparison rules; `UpdateApkInstallerRulesTest` covers permission/installer
classification. The `androidTest` suite still needs a device/emulator; real
installation must be verified by hand (see `docs/updater-qa-checklist.md`).

## Known limitations

- Installation always requires the user to confirm in the system installer; the
  app cannot know the result synchronously. It only reports success after the
  next resume reads a version at least equal to the offered one.
- Google Play–managed installs are out of scope; this updater is for direct APK
  distribution.
- GitHub’s unauthenticated API is limited per IP; the app backs off and uses the
  release-asset fallback, but a shared NAT can still rate-limit briefly.
- An APK whose signer differs from the installed app cannot be installed by
  Android at all; the verifier rejects it earlier with a precise error.
- FCM update pushes are a convenience; correctness never depends on them.
