# Privacy Policy — CropTriage (`com.northfield.croptriage`)

**Effective Date:** December 27, 2026
**Developer:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**Support Contact:** maanindersinghsidhu@gmail.com
**Canonical Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. Offline-First Architecture & Local Data
CropTriage is engineered to run completely offline for core symptom triage, organic IPM dilution math, CameraX macro inspection, and single-bed treatment logging. Garden beds, diagnoses, and spray schedules are stored locally on your device using Android Room and DataStore. We do not collect, sell, or share your local garden logs with third-party advertisers or data brokers.

## 2. Camera Permission (`android.permission.CAMERA`)
Camera access is requested only when you open the **Macro Torch Reticle** to inspect leaf undersides or capture a lesion photo. Video preview frames remain strictly on-device and are never uploaded unless you explicitly trigger **AI Photo Triage**.

## 3. Optional Pro Services (Google Sign-In, Cloud Firestore & Firebase AI Logic)
- **Google Sign-In & Cloud Sync (Optional):** If you choose to sign in via Google Credential Manager, your Firebase Authentication UID and garden records are stored in your isolated user-owned document tree (`/users/{uid}/...`) inside our tenant-scoped Cloud Firestore database (`crop-triage`).
- **Gemini 2.5 Flash Photo Triage (Pro):** When you explicitly tap **Capture & Analyze Leaf**, the selected photo and symptom note are sent securely over HTTPS to Firebase AI Logic (`gemini-2.5-flash`) solely to return your structured IPM diagnosis.
- **Google Play Billing:** Subscription and lifetime purchases (`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`) are processed exclusively by Google Play Billing; Northfield Software LTD never receives your payment card details.

## 4. Data Export & Deletion
You can export your ledger anytime as CSV, plain text, JSON, or PDF. You may delete any individual log inside the app or request complete deletion of optional cloud-synced records by contacting `maanindersinghsidhu@gmail.com` or signing out and deleting local app data.
