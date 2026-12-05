# Themes Center — seasonal and event themes

The Themes Center ships a calendar-driven colour layer on top of the existing
TECH VISION DZ Fluent 2 design system. It changes **accents and a subtle surface
tint only**: layout, typography, geometry, logo, brand mark and navigation are
untouched.

## Where the code lives

| Layer | File |
|---|---|
| Theme ids, categories, ranges, priority model | `core/theme/ThemeModels.kt` |
| The shipped catalogue (dates + colours) | `core/theme/ThemeCatalog.kt`, `core/theme/SeasonalColorSchemes.kt` |
| Calendar resolution and next transition | `core/theme/ThemeSchedule.kt` |
| Manual vs. automatic precedence | `core/theme/ThemeActivation.kt` |
| Midnight/foreground refresh | `core/theme/RememberActiveTheme.kt` |
| Persistence | `core/settings/SettingsPreferences.kt` |
| State holder | `feature/settings/SettingsViewModel.kt` |
| Gallery + live preview UI | `feature/themes/ThemesScreen.kt` |
| Root application | `ui/theme/TechVisionDzTheme.kt`, `TechVisionDzApp.kt` |

## Catalogue and categories

`ThemeCategory` is intentionally coarse and also defines precedence:

1. `NATIONAL` — Yennayer, Independence Day, Revolution Day, Martyrs' Day
2. `RELIGIOUS` — Ramadan, Eid al-Fitr, Eid al-Adha
3. `INTERNATIONAL` — New Year, Christmas, Valentine's Day, Women's Day, Earth Day
4. `TECHNOLOGY` — World Telecommunication Day, Computer Literacy Day
5. `SEASONAL` — spring, summer, autumn, winter

When several definitions match one date (for example Eid al-Adha on 17 May also
matching World Telecommunication Day and spring), the higher `priority` wins.
Ties keep catalogue order, so the result is deterministic.

## Scheduling rules and timezones

- Fixed-date and seasonal events use recurring `MonthDay` ranges, including
  ranges that cross New Year (New Year spans 31 Dec → 2 Jan; winter spans
  1 Dec → 29 Feb).
- Lunar occasions use explicit Gregorian ranges for 2024–2031 in the catalogue
  data (`dateRangesByYear`). The app performs **no platform lunar-calendar
  math**, so behavior is identical on every device and is unit-testable. Add a
  future year by appending data — no scheduler change is required.
- Resolution always uses a `ZoneId`; production passes
  `ZoneId.systemDefault()`. The active theme therefore changes at **local
  midnight** for the device's own timezone, including after a timezone change.
- Language has no effect on dates; locale only affects how the next-change date
  is formatted. All four UI languages (English, Arabic, French, Russian) are
  supported, with RTL handled by the existing app-level language provider.

## Manual and automatic modes

Only one place encodes precedence (`ThemeActivation.resolve`):

- `automaticThemeEnabled = true` → the calendar wins; any manual pick is kept
  but ignored.
- `automaticThemeEnabled = false` → the manual pick wins; `null` means the brand
  default.

UI behavior in the Themes Center:

- Turning automatic **off** converts the currently visible theme into the manual
  pick, so the look does not jump.
- Selecting any theme turns automatic **off**.
- “Restore default look” clears the manual pick and disables automatic mode.
- Future downloadable theme packs can appear in the same gallery without
  changing persistence or activation logic.

## Persistence

Both values live in the existing `SharedPreferences`-backed
`SettingsPreferences` (no new database, no migration):

| Key | Meaning |
|---|---|
| `automatic_theme_enabled` | Automatic schedule on/off (default `true`) |
| `selected_seasonal_theme` | Stable `ThemeId.storageKey`, or absent for default |

The enum **storage key** is persisted, never the ordinal. Unknown keys are
ignored and fall back to the default, so upgrading/downgrading cannot corrupt
the preference.

## Refresh without restart

`rememberActiveSeasonalTheme`:

- reads the settings state and resolves the theme for the device's local date;
- refreshes on `ON_RESUME` via the lifecycle (`repeatOnLifecycle`), so returning
  from the background or changing the timezone updates the look;
- schedules one coroutine for the **next local midnight**, then re-resolves.

There is no polling service and no wake lock. The state is a plain Compose
state read at the root, so applying a theme recomposes the app immediately.

## Design constraints

`TechVisionDzTheme` gained an optional `seasonalTheme` parameter that defaults to
`ThemeId.DEFAULT`. A theme overrides only the Fluent accent ramps (primary,
secondary, tertiary) plus a very light surface tint. Neutral surfaces, typography,
radii, spacing, elevation, motion, logo and navigation are unchanged. Light and
dark variants are defined per theme in `SeasonalColorSchemes`.

## Adding a theme

1. Add an entry to `ThemeId` with a new stable `storageKey`.
2. Add a `ThemeDefinition` (category, `nameRes`, `descriptionRes`, priority,
   ranges) to `ThemeCatalog.themes`.
3. Add light/dark accents to `SeasonalColorSchemes`.
4. Add strings to `values`, `values-ar`, `values-fr`, `values-ru`.
5. Add schedule assertions in `ThemeScheduleTest` if the date range is new.

## Tests

`app/src/test/java/com/techvisiondz/app/core/theme/ThemeScheduleTest.kt` covers
priority, New Year/year-crossing ranges, whole-year coverage, timezone boundaries,
next-transition, manual/automatic precedence and stable keys. Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.techvisiondz.app.core.theme.*"
```
