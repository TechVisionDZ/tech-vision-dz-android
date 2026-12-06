# TECH VISION DZ — Android App

[![GitHub Release](https://img.shields.io/github/v/release/TechVisionDZ/tech-vision-dz-android?include_prereleases&style=flat-square)](https://github.com/TechVisionDZ/tech-vision-dz-android/releases/latest)
[![Min Android](https://img.shields.io/badge/Min%20SDK-36%20%28Android%2016%29-blue?style=flat-square)](https://developer.android.com/about/versions/16)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-37-success?style=flat-square)](https://developer.android.com/)
[![License: Proprietary](https://img.shields.io/badge/License-Proprietary-red?style=flat-square)](LICENSE)
[![Copyright](https://img.shields.io/badge/Copyright-%C2%A9%202026%20TECH%20VISION%20DZ-blue?style=flat-square)](COPYRIGHT.md)

The official Android application for **TECH VISION DZ**, an Algerian technology platform covering the latest in tech news, AI, smartphones, software, and digital trends.

---

## Ownership & Licensing

- **Copyright:** © 2026 TECH VISION DZ. All Rights Reserved.
- **Owner:** Younes Meliani
- **Licensing Model:** Proprietary. The application source code, UI/UX design systems, and original documentation are proprietary to TECH VISION DZ. Unauthorized copying, modification, distribution, or commercial use is strictly prohibited.
- **Third-Party Components:** Third-party libraries, frameworks, SDKs, and services (including Kotlin, Compose, Supabase, Ktor, Coil, and Firebase) remain the property of their respective copyright holders and are governed by their respective open-source licenses.

---

## Release Information

| Metric | Details |
|---|---|
| **Latest Stable Version** | `v1.2.19` |
| **Version Code** | `30` |
| **Minimum Android Version** | Android 16 (API 36) |
| **Compile SDK** | 37 |
| **Target SDK** | 37 |
| **Package Name** | `com.techvisiondz.app` |
| **GitHub Release** | [View v1.2.19 Release](https://github.com/TechVisionDZ/tech-vision-dz-android/releases/tag/v1.2.19) |
| **Official Website Download** | [techvisiondz.com/app](https://techvisiondz.com/app) |

---

## About TECH VISION DZ

TECH VISION DZ is a comprehensive mobile technology news hub covering:
- Technology news & breaking digital industry updates
- Artificial Intelligence (AI) and machine learning developments
- Smartphones, mobile hardware, and gadgets
- Software, operating systems, and applications
- Android & iOS ecosystems
- Digital services, startups, and emerging tech trends

Visit the official website at **[techvisiondz.com](https://techvisiondz.com)**.

---

## Key Features

- **Tech News & Articles** — Stay up to date with real-time tech stories, deep dives, and expert analysis.
- **Multilingual Support** — Fully localized interface and content in **English**, **French**, **Arabic** (with RTL layout support), and **Russian**.
- **Search & Discovery** — Quickly find articles by keywords, topics, or trends.
- **Categories, Tags & Sources** — Browse content organized by precise topics, categories, and curated sources.
- **Author Profiles** — Explore articles written by your favorite tech authors and contributors.
- **Account Management** — Secure sign in, registration, and password recovery.
- **Saved Articles / Bookmarks** — Save articles to your library for offline reading or quick reference.
- **Deep Linking** — Direct article navigation via shared HTTPS links (`https://techvisiondz.com/article/{slug}`).
- **Appearance** — System, Light, and Dark mode support with instant switching.
- **Share App** — One tap opens the native Android sharesheet with the official TECH VISION DZ website.
- **Aurora Glass interface** — A complete blue glass design language with layered translucent surfaces, ambient light, soft gradients and calm motion.

---

## Design System

The interface is built on **Jetpack Compose** with the **TECH VISION DZ “Aurora Glass” design system** maintained inside the app itself. The application UI does not use Material 3 and ships no alternative design system.

- **Kotlin** and **Jetpack Compose**, using Compose UI and Foundation APIs directly.
- The design language lives in `core/ui/harmony` (custom color schemes, type ramp, soft shapes, spacing, elevation, glass surfaces and ambient backdrop).
- **Glassmorphism** — translucent panes with bright top-edge highlights, brand-tinted shadows, blurred ambient light orbs and a blue → violet → aqua brand gradient.
- **Custom Harmony components** shared across screens instead of Material components, so every surface, control, and dialog follows the same visual language.
- **Light and Dark appearances**, driven by a design-token bundle rather than dynamic Material color. Dynamic color is intentionally disabled so the TECH VISION DZ identity is consistent on every device.

---

## Branding

The current release ships a unified brand identity throughout the app:

- **Official TECH VISION DZ logo** used as the in-app brand mark.
- **Unified in-app branding** — headers, loading states, empty states, and the About screen share the same logo and brand treatment.
- **Updated Android launcher icon** with **adaptive** and **monochrome** (themed icon) variants.
- **Updated light and dark splash-screen branding**, so launch matches the theme the app opens in.

The website and the Android application share the same **brand identity**; they are separate implementations, each built with its own stack.

---

## Notifications & Firebase Integration

- **Firebase Cloud Messaging (FCM)** — Integrated with FCM to deliver push notifications for newly published articles, breaking tech news, and platform updates.
- **Notification Settings** — Granular notification control within app settings.
- **Runtime Permissions** — Compliant notification permission requests for Android 13+ (API 33+).

---

## Technical Stack

- **Language**: [Kotlin](https://kotlinlang.org/) `2.2.10`
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Compose BOM `2026.08.00`) with Compose UI and Foundation APIs
- **Design System**: Custom Harmony-inspired design system and components (light & dark themes)
- **Architecture**: MVVM with a repository layer, unidirectional data flow, and Kotlin coroutines/Flow
- **Navigation**: [Jetpack Navigation Compose](https://developer.android.com/jetpack/compose/navigation)
- **Backend & Database**: [Supabase](https://supabase.com/) (Auth, PostgREST, Storage) — Supabase Kotlin SDK `3.2.0`
- **Networking**: [Ktor Client](https://ktor.io/) (OkHttp engine, `3.2.3`) with Kotlin Serialization (`1.8.1`)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) `3.3.0`
- **Notifications**: Firebase Cloud Messaging (Firebase BOM `33.10.0`)
- **Build System**: Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`), Android Gradle Plugin `9.5.3`
- **Release Optimization**: R8 code/resource shrinking (`optimization { enable = true }`) with explicit keep rules in `app/src/main/keepRules/rules.keep`
- **CI/CD**: GitHub Actions automated release workflow (build, sign, verify, publish)

---

## Project Structure

```text
app/
├── src/main/java/com/techvisiondz/app/
│   ├── core/                  # Shared infrastructure
│   │   ├── config/            # App configuration and build-time constants
│   │   ├── data/              # Models, repositories (Supabase-backed), auth/data state
│   │   ├── navigation/        # Navigation graph, routes, deep-link resolution
│   │   ├── network/           # Supabase client provider
│   │   ├── notification/      # FCM service, notification payloads and permissions
│   │   ├── settings/          # Persisted appearance, language and notification preferences
│   │   ├── ui/                # Shared state, formatters, icons, shared components
│   │   │   └── harmony/       # Aurora Glass design system (tokens, theme, glass components)
│   │   └── util/              # Article & app share, download & video URL policies
│   ├── feature/               # Feature modules: home, article, search, category, tag,
│   │                          # author, account, auth, saved, settings, sources
│   └── ui/theme/              # Root theme wrapper that selects the Harmony color scheme
├── src/main/keepRules/        # Explicit R8 keep rules (Room databases, Firebase registrars)
├── src/main/res/
│   ├── drawable/, drawable-nodpi/   # Brand logo, launcher foreground/monochrome, splash art
│   ├── mipmap-anydpi-v26/           # Adaptive launcher icons (with monochrome layer)
│   ├── font/                        # IBM Plex Sans Arabic font family
│   ├── values/                      # Default (English) strings, colors, themes
│   ├── values-night/, values-night-v31/  # Dark colors and dark splash theme
│   ├── values-v31/                  # Android 12+ branded splash theme
│   ├── values-ar/                   # Arabic localization
│   ├── values-fr/                   # French localization
│   └── values-ru/                   # Russian localization
└── src/test/java/com/techvisiondz/app/   # Unit tests (repositories, ViewModels, utilities, theme)
```

`buildSrc` contains the JVM-side release APK verifier (`ReleaseApkVerifier`) used by the `verifyReleaseApk` Gradle task and covered by its own unit tests.

---

## Installation & Distribution

There are two official download channels for the TECH VISION DZ Android app:

1. **Official website** — [techvisiondz.com/app](https://techvisiondz.com/app)
2. **GitHub Releases** — [github.com/TechVisionDZ/tech-vision-dz-android/releases](https://github.com/TechVisionDZ/tech-vision-dz-android/releases)

### Direct APK (v1.2.19)

- [Download `app-release.apk` for v1.2.19 (Version Code 30)](https://github.com/TechVisionDZ/tech-vision-dz-android/releases/download/v1.2.19/app-release.apk)

Production APKs are signed with the project's production signing key and verified through the existing GitHub Actions release workflow before publication. The workflow also publishes an `update-manifest.json` asset that the in-app updater uses to validate version, download URL, and APK SHA-256.

**Minimum supported version:** Android 16 (API 36). Android 15 and earlier are not supported.

---

## Installation & Development

### Requirements
- Android Studio (Koala / Ladybug or newer recommended)
- JDK 17 or higher (the release workflow uses JDK 21)
- Android SDK (Compile SDK 37, Min SDK 36)

### Building the Project
1. Clone the repository:
   ```bash
   git clone https://github.com/TechVisionDZ/tech-vision-dz-android.git
   ```
2. Open the project in Android Studio.
3. Configure local properties in `local.properties` (for Supabase backend URL and anon key).
4. Build and run via Gradle or Android Studio:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Automated Release Process

Releases are produced by the GitHub Actions workflow in `.github/workflows/release.yml`:

- **Version tags** follow `vMAJOR.MINOR.PATCH` (for example `v1.2.19`). Pushing such a tag is the only path that publishes a production release; ordinary pushes to `main` do not.
- **Version validation** — the workflow checks that the tag/release version is a semantic `X.Y.Z` version and matches `versionName` in `app/build.gradle.kts`, then reads `versionCode`/`versionName` back from the built APK.
- **Build and sign** — the APK is built and signed using keystore credentials supplied through protected repository secrets. Secrets are injected only at step scope, the keystore is materialized in the runner's temporary directory, and signing material is deleted afterwards. No secret or signing credential is stored in the repository.
- **Verification** — the `verifyReleaseApk` task inspects the freshly built APK: application ID, version code/name, install permission, FileProvider configuration, structure, SHA-256, and the **production signing certificate** against a pinned public digest. A different certificate fails the release.
- **Monotonic versioning** — the new `versionCode` must be greater than the previous published release's `versionCode`.
- **Publish** — on a successful tag build, the GitHub Release is created with two assets: `app-release.apk` and `update-manifest.json`.
- **Release metadata** — every official tag-push release publishes `update-manifest.json` alongside the APK for distribution tooling. The app itself no longer checks for or installs updates; releases are distributed manually during this development period.

Manual `workflow_dispatch` runs execute the same validation pipeline as a dry run and never create a tag or publish a release.

---

## Release Stability

Release builds are R8-optimized, so reflective entry points are protected explicitly in `app/src/main/keepRules/rules.keep`:

- **Room database constructors** — Room creates each generated database implementation reflectively, so `-keep class * extends androidx.room.RoomDatabase { <init>(); }` keeps constructors such as WorkManager's `WorkDatabase_Impl`. v1.2.17 was missing this rule and crashed at launch inside `androidx.startup.InitializationProvider` with `NoSuchMethodException: androidx.work.impl.WorkDatabase_Impl.<init> []`; v1.2.18 ships the rule.
- **Firebase registrars** — Firebase discovers its `ComponentRegistrar` implementations reflectively, so `-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }` keeps the Kotlin/Coroutines registrars for Messaging and Installations, removing the `Invalid component registrar` startup warnings.
- **Optional services never block startup** — `MainActivity` wraps its startup FCM topic subscription and token retrieval in `runCatching`, so an unavailable Firebase configuration is logged and the app still starts. Push notifications remain a convenience; update correctness depends only on GitHub metadata.
- **Regression guard** — `R8KeepRulesTest` asserts the Room keep rule stays in the build configuration, and `verifyReleaseApk` keeps checking application ID, version, install permission, FileProvider, SHA-256 and the production signing certificate before publication.

---

## Feedback & Contributions

Found a bug or have a suggestion? Please open an issue on the [GitHub Issues](https://github.com/TechVisionDZ/tech-vision-dz-android/issues) page.
