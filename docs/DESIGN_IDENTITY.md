# CropTriage (`com.northfield.croptriage`) — Bespoke Design Identity

## 1. Design Archetype
**Botanical Field Herbarium & Apothecary Ledger** — an earthy, tactile field-agronomy instrument inspired by pressed botanical folios, apothecary glass apothecary labels, and brass-ruled garden notebooks. Every metric uses tabular numerals (`tnum`), every card carries crisp hairline botanical borders instead of muddy shadows, and zero generic purple/grey Material scaffolding is used.

## 2. Verified WCAG AA Color System (`>= 4.5:1` Contrast)
Dynamic Color (Material You) is supported as an **optional toggle** in Settings (`useDynamicColor = false` by default) so the unmistakable CropTriage herbarium identity leads on cold start and Play Store screenshots.

### Light Theme (Herbarium Parchment)
- `background` / `surface`: `#F7F5EE` (Warm Unbleached Herbarium Paper)
- `surfaceContainer` / `surfaceVariant`: `#ECE7D9` (Pressed Linen Ledger)
- `surfaceContainerHigh`: `#E2DCCB`
- `primary`: `#2E7D32` (`onPrimary = #FFFFFF` — contrast **5.13:1**)
- `primaryContainer`: `#CBE8CB` (`onPrimaryContainer = #0F3813` — contrast **11.3:1**)
- `secondary`: `#B85C28` (`onSecondary = #FFFFFF` — contrast **4.57:1**)
- `secondaryContainer`: `#F7DDD0` (`onSecondaryContainer = #4E2006` — contrast **9.4:1**)
- `tertiary`: `#1E5B70` (`onTertiary = #FFFFFF` — contrast **7.2:1**)
- `onSurface` / `onBackground`: `#172118` (Deep Botanical Ink — contrast **15.4:1**)
- `onSurfaceVariant`: `#435045` (Moss Slate — contrast **7.8:1**)
- `error`: `#B3261E` (`onError = #FFFFFF` — contrast **5.6:1**)

### Dark Theme (Night Greenhouse Slate)
- `background` / `surface`: `#131A14` (Night Greenhouse Slate)
- `surfaceContainer` / `surfaceVariant`: `#1C261E` (Dark Pressed Foliage)
- `surfaceContainerHigh`: `#253228`
- `primary`: `#7AD87F` (`onPrimary = #08290B` — contrast **10.8:1**)
- `primaryContainer`: `#1B4D20` (`onPrimaryContainer = #D7F5D8` — contrast **10.6:1**)
- `secondary`: `#F29D6B` (`onSecondary = #381604` — contrast **8.1:1**)
- `secondaryContainer`: `#6B3110` (`onSecondaryContainer = #FFDBC8` — contrast **9.2:1**)
- `tertiary`: `#7CC5DE` (`onTertiary = #082A36` — contrast **8.9:1**)
- `onSurface` / `onBackground`: `#EEF2EA` (contrast **14.8:1**)
- `onSurfaceVariant`: `#BAC6B9` (contrast **9.5:1**)
- `error`: `#F2B8B5` (`onError = #601410`)

## 3. Typography Pairing (`res/font/`)
- **Display & Botanical Headings**: `Fraunces` (`res/font/fraunces.ttf`) — high-character optical serif for crop names, pathology verdicts, and section headers.
- **Body, IPM Rates & Care Steps**: `Plus Jakarta Sans` (`res/font/plus_jakarta_sans.ttf`) — clean geometric humanist sans-serif with `fontFeatureSettings = "tnum"` applied across all dilution calculators, PHI countdowns, and pricing/metrics.
- **Font Scale Resilience**: Tested up to `1.5x` (`150%` `fontScale`) with `FlowRow` / wrapping chips, flexible line heights, and `48.dp` minimum touch targets.

## 4. Bespoke Navigation Paradigm — Symptom Triage Decision Tree
- **No generic 4-tab cookie-cutter shell**.
- **Top Herbarium Masthead** (`statusBarsPadding()`): Editorial `CropTriage` brand mark, active Crop Pill, Tier Status Badge (`Free` / `Pro`), and quick-launch icon actions (`Macro Reticle`, `Bed Log & PHI`, `Settings`).
- **Central Decision Tree Flow**:
  1. **Crop & Soil Context Selector** (42 edible crops & fruit trees).
  2. **Interactive Leaf-Zone Symptom Atlas & Mobile-vs-Immobile Nutrient Matrix (`Canvas`)**: Split-canopy vector plant diagram where tapping **Upper/New Growth**, **Lower/Old Growth**, or **Stem / Leaf Underside / Fruit** animates botanical veins with `HapticFeedbackType.TextHandleMove` and narrows **Mobile (`N`, `P`, `K`, `Mg`)** vs. **Immobile (`Ca`, `Fe`, `B`)** vs. **Fungal/Bacterial/Pest** candidates.
  3. **Pattern Chips & Confirming Field Checks** (interveinal chlorosis, concentric rings, powdery bloom, blossom-end rot, underside webbing).
  4. **Instant Differential Result Card** with look-alike warning (preventing false fungicide sprays on nutrient lockouts) + 1-tap launch into **IPM Spray Dilution & PHI Timer**, **Garden Bed Log**, or **Pro AI Photo Triage**.

## 5. Native Android Superpowers
1. **CameraX Macro Torch Reticle**: Live rear macro camera preview with hardware Torch toggle, `1x–4x` optical/digital zoom slider, and a bespoke `Canvas` mm-calibrated herbarium reticle for inspecting leaf undersides for mites, aphids, and spore pustules (plus gallery/sample fallback when no camera is attached).
2. **Harvest-Safe PHI Countdown Notification + Jetpack Glance Home Screen Widget (`HarvestSafeWidget`)**: Live countdown to safe edible harvest clearance + dusk pollinator-safe spray indicator.
3. **App Shortcuts (`shortcuts.xml`)**: Direct shortcuts for *Leaf Triage*, *Macro Torch*, and *IPM Mixer*.
