# Kebijakan Privasi — CropTriage (`com.northfield.croptriage`)

**Tanggal Efektif:** 27 Desember 2026
**Pengembang:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**Kontak Dukungan:** maanindersinghsidhu@gmail.com
**URL Kebijakan Kanonika:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. Arsitektur Offline-First & Data Lokal
CropTriage direkayasa untuk berjalan sepenuhnya secara offline untuk triage gejala inti, matematika pengenceran IPM organik, inspeksi makro CameraX, dan pencatatan perawatan bedeng tunggal. Bedeng kebun, diagnosis, dan jadwal semprot disimpan secara lokal di perangkat Anda menggunakan Android Room and DataStore. Kami tidak mengumpulkan, menjual, atau membagikan log kebun lokal Anda dengan pengiklan pihak ketiga atau broker data.

## 2. Izin Kamera (`android.permission.CAMERA`)
Akses kamera diminta hanya saat Anda membuka **Macro Torch Reticle** untuk memeriksa sisi bawah daun atau mengambil foto lesi. Bingkai pratinjau video tetap berada di perangkat dan tidak pernah diunggah kecuali Anda secara eksplisit memicu **Triage Foto AI**.

## 3. Layanan Pro Opsional (Google Sign-In, Cloud Firestore & Firebase AI Logic)
- **Google Sign-In & Sinkronisasi Cloud (Opsional):** Jika Anda memilih untuk masuk melalui Google Credential Manager, UID Firebase Authentication dan catatan kebun Anda disimpan dalam hierarki dokumen milik pengguna yang terisolasi (`/users/{uid}/...`) di dalam database Cloud Firestore berlingkup tenant kami (`crop-triage`).
- **Triage Foto Gemini 2.5 Flash (Pro):** Saat Anda secara eksplisit mengetuk **Tangkap & Analisis Daun**, foto dan catatan gejala yang dipilih dikirim dengan aman melalui HTTPS ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan diagnosis IPM terstruktur Anda.
- **Google Play Billing:** Langganan dan pembelian seumur hidup (`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing; Northfield Software LTD tidak pernah menerima detail kartu pembayaran Anda.

## 4. Ekspor & Penghapusan Data
Anda dapat mengekspor ledger Anda kapan saja sebagai CSV, teks biasa, JSON, atau PDF. Anda dapat menghapus log individual apa pun di dalam aplikasi atau meminta penghapusan lengkap catatan yang disinkronkan cloud opsional dengan menghubungi `maanindersinghsidhu@gmail.com` atau keluar dan menghapus data aplikasi lokal.
