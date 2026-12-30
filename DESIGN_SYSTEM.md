# Zikri | ذِكري — Official Design System Reference

> **Identity:** Modern Islamic Editorial Sanctuary  
> **Platform:** Android Native (Jetpack Compose + Material 3, RTL-First, Edge-to-Edge, Offline-First)  
> **Source of Truth:** `app/src/main/java/com/example/ui/theme/` & `app/src/main/java/com/example/ui/designsystem/`

---

## 1. Design Philosophy & Anti-Slop Rules

Every screen in Zikri adheres to five non-negotiable craft principles derived from our design research (`impeccable`, `design-anti-slop`, `no-slop-ui`, `taste-skill`, `hallmark`, `emilkowalski/skills`):

1. **The Arabic Text is the Hero:** Quranic verses, Prophetic Hadiths, and supplications always command generous vertical air, crisp contrast (`>= 12:1`), and editorial Naskh typography (`Amiri`).
2. **Quiet Luxury over Visual Noise:** No loud neon wireframes, no card-in-card stacking, no ornamental emojis in `TopAppBar` titles or section headers, and no decorative blobs.
3. **Purposeful Hierarchy (No Identical Stacked Boxes):** Home and hub screens pair a signature focal hero with asymmetric compact bento rows, horizontal strips, and scannable lists rather than monotonous stacked boxes.
4. **Strict Token Discipline:** All colors, spacing, radii, typography, and motion curves must come from `ZikriDesignTokens`, `ZikriMotion`, and `ZikriTheme`. Never hardcode random hex colors or arbitrary corner radii.
5. **Strict Functionality & Accessibility Preservation:** Visual upgrades never alter business logic, Room schemas, routes, or user data. Every touch target is `>= 44–48dp`, state is never communicated by color alone, and system Reduce Motion + Low-RAM modes are respected everywhere.

---

## 2. Color System

### Default Signature Palette — Warm Ivory & Deep Emerald

| Token | Light Mode | Dark Mode (Midnight Green-Slate) | Usage |
|---|---|---|---|
| `primary` | `#0B5D4B` (Deep Emerald) | `#45BF99` (Luminous Sage-Emerald) | Primary CTA, active tab, active counter |
| `primaryContainer` | `#E7F3EE` (Soft Sage) | `#13362C` (Deep Moss) | Selected chips, soft pill backgrounds |
| `secondary` | `#2B7A68` (Calm Sage Teal) | `#67D4B6` (Soft Mint) | Secondary highlights & supporting icons |
| `accent` | `#B88A44` (Muted Gold) | `#D4AF6A` (Champagne Gold) | **Sparingly:** streaks, completion seals, sacred highlights |
| `background` | `#FAF8F3` (Warm Ivory) | `#0B1412` (Midnight Green) | Screen canvas (never harsh `#000000`) |
| `surface` / `cardBackground` | `#FFFFFF` (Alabaster Paper) | `#121E1B` (Deep Forest Surface) | Cards, sheets, dialogs, top/bottom bars |
| `surfaceVariant` | `#F1EEE6` (Warm Sand) | `#1A2A26` (Elevated Jade Slate) | Search fields, muted containers, inactive tabs |
| `primaryText` | `#131E1B` (Charcoal Ink) | `#F2EFE8` (Warm Alabaster) | Primary copy & Arabic supplications (`> 14:1` contrast) |
| `secondaryText` | `#51625D` (Muted Slate) | `#98AEA6` (Soft Sage Gray) | Metadata, sources, dates (`> 6:1` contrast) |
| `border` / `divider` | `#E4E0D5` (Warm Hairline) | `#243833` (Pine Hairline) | `0.8–1.0dp` card borders & section dividers |
| `success` / container | `#0F7A54` / `#E3F5ED` | `#34D399` / `#0D3B2E` | Sahih Hadith badge, completed dhikr/tasks |
| `warning` / container | `#B4690E` / `#FEF3DE` | `#FBBF24` / `#3E2A0B` | Hasan Hadith badge, permission advisories |
| `error` / container | `#B91C1C` / `#FDECEC` | `#F87171` / `#421417` | Validation errors, destructive confirmation |

*User-selectable alternative palettes (`GOLD`, `SAPPHIRE`, `ROSE`, `TURQUOISE`) remain supported and inherit the same Warm Ivory / Midnight Slate surface hierarchy.*

---

## 3. Typography System

Bundled 100% offline in `app/src/main/res/font/` under SIL Open Font License (OFL):

- **UI Font (`ZikriUiFontFamily`) — IBM Plex Sans Arabic** (`Regular`, `Medium`, `SemiBold`, `Bold`): Clean geometric Arabic precision for navigation, headers, badges, numbers, and settings.
- **Reading Font (`ZikriReadingFontFamily`) — Amiri** (`Regular`, `Bold`): Authentic classical Naskh Arabic typeface with full tashkeel clarity for Quranic verses, Hadiths, Adhkar, and Duas.

| Role | Font Family | Weight | Size / Line Height |
|---|---|---|---|
| `displayLarge` | IBM Plex Sans Arabic | Bold | `30sp / 42sp` |
| `displayMedium` | IBM Plex Sans Arabic | Bold | `26sp / 36sp` |
| `headlineLarge` | IBM Plex Sans Arabic | Bold | `24sp / 34sp` |
| `headlineMedium` | IBM Plex Sans Arabic | Bold | `21sp / 30sp` |
| `headlineSmall` | IBM Plex Sans Arabic | SemiBold | `19sp / 27sp` |
| `titleLarge` | IBM Plex Sans Arabic | Bold | `20sp / 28sp` |
| `titleMedium` | IBM Plex Sans Arabic | SemiBold | `16.5sp / 24sp` |
| `titleSmall` | IBM Plex Sans Arabic | SemiBold | `14.5sp / 21sp` |
| `bodyLarge` | IBM Plex Sans Arabic | Regular | `16sp / 26sp` |
| `bodyMedium` | IBM Plex Sans Arabic | Regular | `14sp / 22sp` |
| `bodySmall` | IBM Plex Sans Arabic | Regular | `12.5sp / 19sp` |
| `labelLarge` | IBM Plex Sans Arabic | SemiBold | `13.5sp / 19sp` |
| `labelMedium` | IBM Plex Sans Arabic | Medium | `12sp / 16sp` |
| `labelSmall` | IBM Plex Sans Arabic | Medium | `10.5sp / 14sp` |
| **Dynamic Reading (`Amiri`)** | Amiri | Regular / Bold | Auto-scaled `18–26sp × userFontScale`, line height `1.82–1.92x` |

---

## 4. Spacing, Shapes & Elevation Tokens

- **Spacing (`ZikriSpacing`)**: `xs = 4dp`, `sm = 8dp`, `md = 12dp`, `lg = 16dp`, `xl = 20dp`, `xxl = 24dp`, `xxxl = 32dp`, `huge = 40dp`.
- **Corner Radii (`ZikriRadius`)**:
  - `sm = 10dp` (compact pills, badges, small chips)
  - `md = 14dp` (buttons, inputs, compact tiles)
  - `lg = 20dp` (standard content cards, category cards)
  - `xl = 26dp` (dialogs, bottom sheets, signature hero cards)
  - `pill = 999dp` (circular icon buttons & counter capsules)
- **Elevation (`ZikriElevation`)**: `none = 0dp`, `subtle = 1dp`, `raised = 3dp`, `modal = 8dp`. Prefer hairline borders over heavy drop shadows, especially in Dark Mode.

---

## 5. Responsive Layout & RTL Rules

`rememberZikriLayoutMetrics()` adapts every screen dynamically without fixed heights:
- **Compact Phone (`< 600dp`)**: `horizontalPadding = 16dp`, `2` category columns, bottom `NavigationBar`.
- **Medium / Foldable / Landscape (`600–839dp`)**: `horizontalPadding = 24dp`, `maxWidth = 760dp`, `3` category columns, RTL start `NavigationRail`.
- **Expanded Tablet (`>= 840dp`)**: `horizontalPadding = 32dp`, `maxWidth = 980dp`, `4` category columns, RTL start `NavigationRail`.

---

## 6. Motion Guidelines (`ZikriMotion.kt`)

- **Curve:** Crisp `ease-out` (`CubicBezierEasing(0.22f, 1f, 0.36f, 1f)`) for entrances, expansions, and RTL screen slides (`180–240ms`).
- **Tactile Press Feedback:** Subtle `0.975f` spring press scale (`dampingRatio = 0.72f`, `stiffness = 420f`) on primary buttons and Dhikr counters — zero sluggishness.
- **Reduced Motion:** When Android `ANIMATOR_DURATION_SCALE == 0` or `ActivityManager.isLowRamDevice() == true`, continuous animations cease and transitions simplify to instant fades.

---

## 7. Reusable Component Catalog (`ui/designsystem/ZikriComponents.kt`)

`ZikriAdaptiveContainer`, `ZikriTopBar`, `ZikriCard`, `ZikriHeroCard`, `ZikriSectionHeader`, `ZikriPrimaryButton`, `ZikriSecondaryButton`, `ZikriIconButton`, `ZikriTextField`, `ZikriStatusBadge`, `ZikriProgressIndicator`, `ZikriDialog`, `ZikriEmptyState`, `ZikriLoadingState`, `ZikriCounterBadge`, `ZikriFavoriteButton`, `computeDynamicReadingMetrics()`.
