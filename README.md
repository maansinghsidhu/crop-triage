# CropTriage — Garden Pest, Nutrient & Organic IPM Ledger

**Diagnose garden blights & nutrient lockouts offline with organic IPM & PHI safety.**

CropTriage (`com.northfield.croptriage`) is an offline-first Android agronomy tool built for home vegetable growers, orchardists, and market gardeners. It pairs a deterministic **Symptom Triage Decision Tree** across **42 edible crops and fruit trees** with an **Interactive Leaf-Zone Symptom Atlas**, **OMRI-listed Organic IPM Dilution Calculators**, **Pre-Harvest Interval (PHI) Harvest-Safe Countdowns**, and a **CameraX Macro Torch Reticle** for underside pest inspection.

## Key Features

### Free Tier (100% Offline, Zero Ads, Zero Forced Login)
- **Symptom Triage Decision Tree**: Narrow mobile (`N`, `P`, `K`, `Mg`) vs. immobile (`Ca`, `Fe`, `B`) nutrient lockouts from fungal blights and sap-feeding pests across 42 vegetables and fruit trees.
- **Interactive Leaf-Zone Canvas Atlas**: Tap upper/new canopy, lower/old canopy, or stem/underside zones to visualize chlorosis, concentric rings, powdery bloom, and look-alike guards.
- **Organic IPM Tank-Mix Calculator**: Exact US (`gal / fl oz / tbsp / tsp`) and Metric (`L / mL`) rates for 12 OMRI-listed organic inputs with pollinator dusk-spray safety windows.
- **CameraX Macro Torch Reticle**: Built-in 1x-4x macro loupe with millimeter reticle and flashlight toggle for leaf-underside mite and spore checks.
- **Garden Bed Log & Harvest-Safe Widget**: Track active PHI clearance dates with notifications, home screen Glance widget, CSV, and plain-text export.

### CropTriage Pro (Google Play Billing v8)
- **Gemini 2.5 Flash Multimodal Lesion Triage**: Analyze leaf, stem, and fruit photos with structured JSON OMRI IPM recommendations and PHI limits.
- **Unlimited Garden Beds & Orchard Blocks**: Track recurring seasonal pathogen pressure across multiple beds and years.
- **Printable IPM Compliance PDF**: Export clean market-garden spray and harvest-clearance ledgers.
- **Multi-Device Cloud Sync**: Optional Google Sign-In and tenant-scoped Cloud Firestore backup.

## Privacy Guarantee
- Core triage, calculators, camera reticle, and bed logs run **100% offline** in local Room/DataStore storage.
- **Zero ads, zero tracking SDKs, zero mandatory account walls**.
- Optional cloud sync and AI photo triage are invoked only when explicitly requested by the user.
- See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) or [Online Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage).

## Building from Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
