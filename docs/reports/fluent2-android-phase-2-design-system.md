# Phase 2 Design System & Visual Identity Report: Tech Vision DZ Android (Harmony Redesign)

## 1. Executive Summary

This report establishes the complete visual identity, branding specifications, and **Microsoft Harmony-inspired design system** for the Tech Vision DZ Android application, following the owner's explicit approval of **Direction B — Premium Vision** for the logo redesign and Microsoft Harmony for the UI architecture.

In accordance with Phase 2 guidelines:
- No production application source files, backend services, or existing branding assets have been replaced or modified.
- All specifications, token architectures, and brand concepts are documented below for final review and owner approval before entering Phase 3.

---

## 2. Logo Design — Premium Vision (Direction B)

Following the owner's selection of **Direction B — Premium Vision**, the brand identity has been elevated to emphasize technological leadership, optical precision, and innovation in Algeria.

### Concept & Symbolism
- **The Optical Lens & Vision**: A precise geometric aperture/lens forming the outer structural ring, symbolizing clarity of vision and technological foresight.
- **The Glowing Core**: A suspended, multi-faceted luminous core at the center representing digital intelligence, connectivity, and the dynamic energy of Algeria's tech ecosystem.
- **Geometric Precision**: Crafted using strict mathematical proportions (golden ratio scaling) to ensure absolute crispness across high-density mobile screens.

### Logo Variants & Specifications
1. **Primary Logo (Full Brandmark)**: Combines the Premium Vision optical symbol with the bold "TECH VISION DZ" wordmark using IBM Plex Sans Arabic typography. Optimized for high-visibility headers and splash screens.
2. **Symbol-Only Mark**: Standalone optical core icon designed specifically for compact UI placements (e.g., top navigation bars, loading indicators).
3. **Light Background Variant**: High-contrast dark obsidian symbol with electric blue (#33A5FF) core accents on luminous white/off-white surfaces.
4. **Dark Background Variant**: Luminous silver-blue structural rings with glowing electric blue and teal core highlights on deep space-navy (#06080F) surfaces.
5. **Monochrome Version**: Solid black/white single-color representation for accessibility, printing, and system notifications.

---

## 3. Android Branding Assets Specifications

To align with modern Android design guidelines and the Harmony aesthetic:

- **Launcher Icon (`@mipmap/ic_launcher`)**:
  - **Adaptive Foreground (`ic_launcher_foreground.png`)**: Premium Vision optical lens symbol centered within the safe 66% viewport zone.
  - **Adaptive Background (`ic_launcher_background.xml`)**: Deep gradient canvas transitioning from space-navy (`#06080F`) to rich slate blue (`#0F1320`).
  - **Monochrome Icon (`ic_launcher_monochrome.png`)**: Tintable vector silhouette supporting Android 13+ Material You dynamic theming.
- **Splash Screen Branding**:
  - Centered full brand logo with smooth fade-in and scale spring animation, complying with Android 12+ (`SplashScreen` API).
- **In-App Branding Header**:
  - Light and dark variant headers (`brand_logo_light.png` / `brand_logo_dark.png`) tailored for account and settings screens.

---

## 4. Harmony Design Token Architecture

The design token system bridges Microsoft Harmony principles with Jetpack Compose Material 3 `ColorScheme` and custom extension objects.

### Approved Color Palette & Tokens

#### Dark Theme Tokens (`TechVisionDarkColorScheme`)
- **Primary Electric Blue**: `#33A5FF` (Interactive elements, primary actions, active states)
- **Primary On-Color**: `#00264B`
- **Primary Container**: `#0E2B4E`
- **Secondary Teal**: `#00C7A1` (Accent highlights, success states, badges)
- **Secondary On-Color**: `#003829`
- **Tertiary Violet**: `#A78BFA` (Special features, AI tags)
- **Dark Background**: `#06080F` (Base window background)
- **Surface Level 1 (Lowest)**: `#06080F`
- **Surface Level 2 (Low)**: `#0A0E1A`
- **Surface Level 3 (Default)**: `#0F1320` (Cards, bottom sheets)
- **Surface Level 4 (High)**: `#151B2E` (Dialogs, elevated menus)
- **Surface Level 5 (Highest)**: `#1C2438` (Toolbars, navigation headers)
- **Outline / Border**: `#263050` (Subtle container borders)
- **Text / On-Surface**: `#EEF1F7` (Headings), `#D0D6E4` (Body), `#9AA6BD` (Muted/Secondary text)
- **Error**: `#F43F5E`, **OnError**: `#3B0710`

#### Light Theme Tokens (`TechVisionLightColorScheme`)
- **Primary Electric Blue**: `#0066CC`
- **Primary On-Color**: `#FFFFFF`
- **Primary Container**: `#DBEAFE`
- **Secondary Teal**: `#007266`
- **Secondary On-Color**: `#FFFFFF`
- **Tertiary Violet**: `#6D4DBE`
- **Light Background**: `#F0F4F8`
- **Surface Level 1 (Lowest)**: `#FFFFFF`
- **Surface Level 2 (Low)**: `#F0F4F8`
- **Surface Level 3 (Default)**: `#FFFFFF`
- **Surface Level 4 (High)**: `#E4EAF2`
- **Surface Level 5 (Highest)**: `#D4DCE8`
- **Outline / Border**: `#D4DCE8`
- **Text / On-Surface**: `#0A1628` (Headings), `#1A2332` (Body), `#5A6B82` (Muted text)
- **Error**: `#DC2626`, **OnError**: `#FFFFFF`

---

## 5. Typography System

Retaining **IBM Plex Sans Arabic** as the unified typeface across Arabic, French, and English locales:

- **Display (Large / Medium / Small)**: 40sp / 34sp / 30sp (SemiBold / Bold) — Editorial heroes.
- **Headline (Large / Medium / Small)**: 26sp / 24sp / 21sp (Bold) — Section titles.
- **Title (Large / Medium / Small)**: 20sp / 17sp / 15sp (SemiBold) — Card titles, headers.
- **Body (Large / Medium / Small)**: 16sp / 14sp / 12sp (Normal) — Article text and metadata with generous line heights (26sp / 24sp / 18sp).
- **Label (Large / Medium)**: 14sp / 12sp (SemiBold) — Buttons, tabs, chips.

---

## 6. Shape and Elevation System

### Corner Radii Scale
- **Small (Buttons, Chips, Badges)**: 6dp
- **Medium (Cards, Input Fields)**: 12dp
- **Large (Dialogs, Bottom Sheets)**: 20dp
- **Extra Large (Modals, Full Overlays)**: 28dp

### Elevation & Shadows (Harmony Layering)
- **Level 0 (Flat)**: 0dp (Base background)
- **Level 1 (Subtle Card)**: 1dp elevation + 1dp solid border (`#263050` dark / `#D4DCE8` light) for crisp separation without heavy drop shadows.
- **Level 2 (Dropdown / Popover)**: 4dp elevation with soft ambient blur.
- **Level 3 (Modal / Dialog / Bottom Sheet)**: 12dp elevation with focusedScrim background overlay.

---

## 7. Motion System Principles

- **Standard Duration**: 200ms–300ms for standard UI state changes; 150ms for micro-interactions (button presses, toggles).
- **Easing Curves**: Fast-out-slow-in (`cubic-bezier(0.4, 0.0, 0.2, 1)`) for natural physical movement.
- **Reduced Motion**: Respects system accessibility settings (`transitionScale == 0f`), substituting complex motion with instantaneous opacity crossfades.

---

## 8. Android Design Architecture

- Implemented as a modular Jetpack Compose extension package (`com.techvisiondz.app.ui.fluent2`).
- Seamlessly wraps Material 3 primitives with Harmony design tokens, custom shape definitions, and subtle border modifiers.
- Fully preserves existing MVVM view models, repository connections, and type-safe navigation routes.

---

## 9. Accessibility Considerations (WCAG 2.2 AA)

- **Contrast Ratios**: All text tokens meet or exceed 4.5:1 (normal text) and 3:1 (large text) against their respective surfaces in both Light and Dark modes.
- **Touch Targets**: Minimum interactive touch target size enforced at 48x48dp.
- **Screen Readers**: Comprehensive `contentDescription` mappings across all interactive elements.

---

## 10. Phase 3 Preparation & Owner Approval Gates

### Decisions Requiring Owner Sign-Off:
1. **Logo Artwork Approval**: Formal acceptance of the **Premium Vision (Direction B)** vector concept.
2. **Phase 3 Authorization**: Approval to proceed to Phase 3 (Core UI Components implementation).

---

*End of Phase 2 Report.*
