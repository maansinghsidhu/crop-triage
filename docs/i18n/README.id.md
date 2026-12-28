# CropTriage (`id`) — Hama Tanaman, Nutrisi & Ledger IPM Organik

**Diagnosis blar tanaman & lockout nutrisi secara offline dengan IPM organik & keselamatan PHI.**

CropTriage (`com.northfield.croptriage`) adalah alat agronomi Android offline-first yang dibuat untuk petani sayuran rumahan, pekebun buah, dan tukang kebun pasar. Alat ini memadukan **Pohon Keputusan Triage Gejala** deterministik di **42 tanaman pangan dan pohon buah** dengan **Atlas Gejala Zona Daun Interaktif**, **Kalkulator Pengenceran IPM Organik terdaftar OMRI**, **Hitung Mundur Aman Panen Pre-Harvest Interval (PHI)**, dan **Reticle Macro Torch CameraX** untuk inspeksi hama sisi bawah.

## Fitur Utama

### Tier Gratis (100% Offline, Tanpa Iklan, Tanpa Login Wajib)
- **Pohon Keputusan Triage Gejala**: Sempitkan penguncian nutrisi mobile (`N`, `P`, `K`, `Mg`) vs immobile (`Ca`, `Fe`, `B`) dari hawar jamur dan hama penghisap getah di 42 sayuran dan pohon buah.
- **Atlas Kanvas Zona Daun Interaktif**: Ketuk kanopi atas/baru, kanopi bawah/tua, atau zona batang/sisi bawah untuk memvisualisasikan klorosis, cincin konsentris, lapisan tepung, dan pengawal mirip.
- **Kalkulator Campuran Tangki IPM Organik**: Takaran US (`gal / fl oz / tbsp / tsp`) dan Metrik (`L / mL`) yang tepat untuk 12 input organik terdaftar OMRI dengan jendela keselamatan semprot senja penyerbuk.
- **Reticle Macro Torch CameraX**: Lup makro 1x-4x internal dengan reticle milimeter dan tombol senter untuk pemeriksaan tungau dan spora sisi bawah daun.
- **Log Bedeng Kebun & Widget Aman Panen**: Lacak tanggal pembersihan PHI aktif dengan pemberitahuan, widget Glance layar beranda, CSV, dan ekspor teks biasa.

### CropTriage Pro (Google Play Billing v8)
- **Triage Lesi Multimodal Gemini 2.5 Flash**: Analisis foto daun, batang, dan buah dengan rekomendasi IPM OMRI JSON terstruktur dan batas PHI.
- **Bedeng Kebun & Blok Kebun Tak Terbatas**: Lacak tekanan patogen musiman yang berulang di beberapa bedeng dan tahun.
- **PDF Kepatuhan IPM yang Dapat Dicetak**: Ekspor ledger semprot kebun pasar dan pembersihan panen yang bersih.
- **Sinkronisasi Cloud Multi-Perangkat**: Opsional Google Sign-In dan cadangan Cloud Firestore berlingkup tenant.

## Jaminan Privasi
- Triage inti, kalkulator, reticle kamera, dan log bedeng berjalan **100% offline** di penyimpanan lokal Room/DataStore.
- **Tanpa iklan, tanpa SDK pelacakan, tanpa dinding akun wajib**.
- Sinkronisasi cloud opsional dan triage foto AI dipanggil hanya saat diminta secara eksplisit oleh pengguna.
- Lihat [PRIVACY_POLICY.md](../../PRIVACY_POLICY.md) atau [Kebijakan Privasi Online](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage).
