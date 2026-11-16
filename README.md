# TECH VISION DZ — Android App

[![GitHub Release](https://img.shields.io/github/v/release/nnou64396/tech-vision-dz-android?include_prereleases&style=flat-square)](https://github.com/nnou64396/tech-vision-dz-android/releases/latest)
[![Min Android](https://img.shields.io/badge/Min%20SDK-26%20%28Android%208.0%29-blue?style=flat-square)](https://developer.android.com/about/versions/oreo)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-37-success?style=flat-square)](https://developer.android.com/)
[![License](https://img.shields.io/badge/License-MIT-orange?style=flat-square)](LICENSE)

The official Android application for **TECH VISION DZ**, an Algerian technology platform covering the latest in tech news, AI, smartphones, software, and digital trends.

---

## Release Information

| Metric | Details |
|---|---|
| **Latest Stable Version** | `v1.2.11` |
| **Version Code** | `22` |
| **Minimum Android Version** | Android 8.0 Oreo (API 26) |
| **Target Android Version** | Android 14+ (API 37) |
| **Package Name** | `com.techvisiondz.app` |
| **GitHub Release** | [View v1.2.11 Release](https://github.com/nnou64396/tech-vision-dz-android/releases/tag/v1.2.11) |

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
- **Categories & Tags** — Browse content organized by precise topics and categories.
- **Author Profiles** — Explore articles written by your favorite tech authors and contributors.
- **Account Management** — Secure sign in, registration, and password recovery.
- **Saved Articles / Bookmarks** — Save articles to your library for offline reading or quick reference.
- **Deep Linking** — Direct article navigation via shared HTTPS links (`https://techvisiondz.com/article/{slug}`).
- **Theme Customization** — System, Light, and Dark mode support with instant switching.

---

## Notifications & Firebase Integration

- **Firebase Cloud Messaging (FCM)** — Integrated with FCM to deliver push notifications for newly published articles, breaking tech news, and platform updates.
- **Notification Settings** — Granular notification control within app settings.
- **Runtime Permissions** — Compliant notification permission requests for Android 13+ (API 33+).

---

## Technical Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design
- **Architecture**: Modern Android architecture with unidirectional data flow and ViewModels
- **Backend & Database**: [Supabase](https://supabase.com/) (Auth, Database, Realtime)
- **Networking**: [Ktor Client](https://ktor.io/) & Kotlin Serialization
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
- **Notifications**: Firebase Cloud Messaging (FCM)

---

## Project Structure

```text
app/
├── src/main/java/com/techvisiondz/app/
│   ├── core/                  # Core config, navigation, data repositories, notifications, settings
│   ├── feature/               # Feature modules (home, article, search, category, author, tag, account, auth, saved, settings)
│   └── ui/theme/              # Material 3 theme definitions & color schemes
└── src/main/res/
    ├── values/                # Default (English) strings & values
    ├── values-ar/             # Arabic localization
    ├── values-fr/             # French localization
    └── values-ru/             # Russian localization
```

---

## Installation & Development

### Requirements
- Android Studio (Koala / Ladybug or newer recommended)
- JDK 17 or higher
- Android SDK (Compile SDK 37, Min SDK 26)

### Building the Project
1. Clone the repository:
   ```bash
   git clone https://github.com/nnou64396/tech-vision-dz-android.git
   ```
2. Open the project in Android Studio.
3. Configure local properties in `local.properties` (for Supabase backend URL and anon key).
4. Build and run via Gradle or Android Studio:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Updates & Distribution

- **Official App Stores**: TECH VISION DZ should be downloaded exclusively from official app stores authorized to distribute the application.
- **Application Updates**: All future application updates must be obtained through the official app store where the application was installed.
- **Role of GitHub**: This repository is used solely for source code management, project documentation, issue tracking, and open development collaboration. GitHub is not used as an application download channel or APK distribution mechanism.
- **Manual APK Warnings**: Users should never be instructed to download or install APK files manually from third-party sites or direct file links.

---

## Feedback & Contributions

Found a bug or have a suggestion? Please open an issue on the [GitHub Issues](https://github.com/nnou64396/tech-vision-dz-android/issues) page.
