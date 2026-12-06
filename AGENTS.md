# Instructions for AI Coding Agents (TECH VISION DZ Android)

## Project Identity & Ownership
- **Project Name:** TECH VISION DZ Android App (`com.techvisiondz.app`)
- **Owner:** TECH VISION DZ / Younes Meliani
- **Licensing:** Proprietary — All Rights Reserved.

## Architecture & Technology Stack
- **Language:** Kotlin `2.2.10` (Kotlin DSL in build files)
- **UI Toolkit:** Jetpack Compose (Compose BOM `2026.08.00`, Compose UI & Foundation APIs)
- **Design System:** Custom Fluent 2-inspired design system located in `core/ui/fluent2` (Light & Dark modes, seasonal themes). **Do not replace with Material 3.**
- **Architecture:** MVVM with repository pattern, Kotlin Coroutines & Flow, Jetpack Navigation Compose.
- **Backend & Services:** Supabase Kotlin SDK (`3.2.0`), Ktor Client (`3.2.3`), Coil (`3.3.0`), Firebase Cloud Messaging (FCM BOM `33.10.0`), AndroidX WorkManager.
- **Release & Distribution:** GitHub Actions automated release pipeline (`release.yml`), R8 code/resource optimization with explicit keep rules (`app/src/main/keepRules/rules.keep`), and automated release verification (`verifyReleaseApk`).

## Operating Rules for AI Agents
1. **Preserve Architecture:** Respect the existing project architecture, package structure, and custom design system. Do not introduce unauthorized architectural shifts or competing design systems.
2. **Inspect Before Modifying:** Always inspect existing code implementations and documentation before proposing or applying changes.
3. **Avoid Unnecessary Dependencies:** Do not add new library dependencies unless strictly required and authorized.
4. **Security & Secrets:**
   - Never expose, log, or hardcode secrets, API keys, Supabase credentials, or signing keys.
   - Respect Android security, privacy, and permission guidelines.
5. **Protected Files & Workflows:**
   - **Never modify** release signing, keystore configurations, or GitHub Actions workflows (`.github/workflows/release.yml`) without explicit authorization.
   - **Never execute** Git commit, push, merge, reset, or destructive git operations without explicit user approval.
6. **Code Style:** Follow official Kotlin coding style (`kotlin.code.style=official`) and project conventions.
7. **No Fabricated APIs:** Do not invent APIs, configuration properties, or backend schema structures. Verify against project models and Supabase schemas.
