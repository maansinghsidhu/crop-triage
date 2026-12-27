# CropTriage (`crop-triage`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #45 of 150 (Wave 2 · Position #15/30)
- **Package ID:** `com.northfield.croptriage`
- **Google Play Title (`<= 30` chars):** `CropTriage: Garden Pest & IPM`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `crop-triage-fzm5y`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `crop-triage`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Diagnose garden blights & nutrient lockouts offline with organic IPM & PHI safety.
- **Competitor Gap Verified:** Top Play plant-disease apps attract heavy 1-star backlash for $6-$10/week dark-pattern free trials, premature annual billing, and alarmist false-positive fungus alerts on healthy leaves without edible-crop organic IPM dilution math or Pre-Harvest Interval (PHI) safety guidance.
- **Primary ASO Keyword:** `vegetable leaf disease guide`
- **Secondary ASO Keywords:** `fruit tree pest identifier`, `organic ipm garden spray`, `plant nutrient deficiency`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Symptom Triage Decision Tree**
- **Design Archetype:** Botanical Field Herbarium & Apothecary Ledger
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F5EE` · Dark Surface: `#131A14`
  - Primary Accent: `#2E7D32` · Secondary Accent: `#B85C28`
- **Typography Pairing:** Fraunces (Botanical Headings) + Plus Jakarta Sans (IPM Rates & Care Steps) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Leaf-Zone Symptom Atlas & Mobile-vs-Immobile Nutrient Matrix (tap old vs. new leaf chlorosis/necrosis patterns to narrow N/K/Mg vs. Fe/Ca/B & fungal lesions)
- **Native Android Superpower:** CameraX Macro Torch Reticle (leaf-underside pest check) & Harvest-Safe PHI Countdown Notification
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Deterministic edible-crop and fruit-tree pathology key separating mobile (N, P, K, Mg) vs. immobile (Ca, Fe, B) nutrient chlorosis from fungal/bacterial/pest lesions across 40+ crops, paired with OMRI-listed organic IPM spray dilution calculators and Pre-Harvest Interval (PHI) + pollinator dusk-spray timers.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline symptom triage key for 40+ vegetables & fruit trees separating nutrient deficiencies from blights and pests
- Interactive mobile-vs-immobile nutrient chlorosis matrix and organic IPM tank-mix dilution calculator (per gallon/liter)
- Single-garden bed treatment log with Pre-Harvest Interval (PHI) safe-pick countdown and pollinator timing alerts
- Clean plain-text & CSV treatment schedule export with zero ads and zero mandatory sign-in

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`croptriage_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`croptriage_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`croptriage_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal crop blight & pest photo triage with structured OMRI-safe IPM plans and PHI limits
- Multi-device cloud backup & seasonal bed sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Printable Homestead & Market-Garden IPM Compliance PDF log with spray dates, active ingredients, and harvest clearances
- Multi-bed & orchard block analytics tracking recurring seasonal pathogen pressure across years
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal leaf, stem, and fruit lesion analyzer distinguishing early/late blight, powdery mildew, and blossom-end rot from nutrient lockouts with structured JSON IPM recipes and PHI warnings.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/garden_beds`, `users/{uid}/crop_diagnoses`, `users/{uid}/ipm_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-leaf-symptom-triage.yaml`
- `.maestro/02-organic-ipm-dilution-and-phi.yaml`
- `.maestro/03-pro-ai-blight-diagnosis-and-pdf.yaml`
