# Contributing to TECH VISION DZ Android

Thank you for your interest in the TECH VISION DZ Android application. Because this project is a **proprietary application** owned by TECH VISION DZ and Younes Meliani, external public contributions are subject to strict authorization.

## Contribution Policy

1. **Authorization Required:** All contributions, patches, and feature requests must be explicitly authorized by the project owner (Younes Meliani) or core maintainers.
2. **No Public Redistribution:** Unauthorized forks, redistribution, or publishing of source code or compiled APKs derived from this repository are strictly prohibited.
3. **Coding Standards:**
   - Follow idiomatic Kotlin (`2.2.10+`) and Jetpack Compose conventions consistent with the existing codebase.
   - Maintain the established MVVM architecture, repository patterns, and unidirectional data flow.
   - Adhere to the project's custom Fluent 2-inspired design system (`core/ui/fluent2`) rather than introducing competing Material 3 components unless authorized.
4. **Security & Privacy:**
   - **Never commit secrets**, API keys, Supabase credentials, signing keystores, or private configuration files (`local.properties`, `keystore.properties`).
   - Respect Android runtime permission best practices, data extraction rules, and network security policies.
5. **Quality Assurance:**
   - Ensure unit and UI tests pass successfully (`./gradlew test`, `./gradlew connectedAndroidTest`).
   - Do not introduce unnecessary dependencies or alter architectural boundaries without explicit approval.
