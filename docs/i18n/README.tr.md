# CropTriage — Bahçe Zararlıları, Besin ve Organik IPM Defteri

**Organik IPM ve bekleme süreleriyle bahçe hastalıklarını ve besin kilitlenmelerini çevrimdışı teşhis edin.**

CropTriage (`com.northfield.croptriage`), ev sebze yetiştiricileri, meyveciler ve pazar bahçıvanları için tasarlanmış çevrimdışı öncelikli bir Android tarım aracıdır. **42 yenilebilir ürün ve meyve ağacı** için deterministik bir **Symptom Triage Karar Ağacı**'nı, **Yaprak Bölgesi Semptom Atlası**, **OMRI listeli Organik IPM Seyreltme Hesaplayıcıları**, **Hasat Öncesi Bekleme Süresi (PHI)** ve zararlı denetimi için **Makro Fener** ile birleştirir.

## Temel Özellikler

### Ücretsiz Sürüm (%100 Çevrimdışı, Reklam Yok, Zorunlu Giriş Yok)
- **Semptom Triage Ağacı**: 42 bitkide mobil (`N`, `P`, `K`, `Mg`) ve hareketsiz (`Ca`, `Fe`, `B`) besin kilitlenmelerini, mantar hastalıklarını ve zararlıları ayırt edin.
- **İnteraktif Yaprak Bölgesi Atlası**: Kloroz ve lekelenmeleri tanımlamak için üst, alt kanopi veya gövde/alt yüzeylere dokunun.
- **Organik IPM Depo Karışım Hesaplayıcı**: Arı güvenliğiyle birlikte 12 OMRI listeli girdi için tam ABD ve metrik oranları.
- **Makro Fener Retikülü**: Akar ve spor kontrolleri için milimetrik retiküllü dahili 1x-4x büyüteç.
- **Bahçe Yatağı Günlüğü ve Widget**: Bildirimler, ana ekran bileşeni, CSV ve düz metin dışa aktarımı ile aktif PHI sürelerini takip edin.

### CropTriage Pro (Google Play Billing)
- **Gemini 2.5 Flash YZ Lezyon Triage**: Yaprak, gövde ve meyve fotoğraflarını yapılı OMRI IPM önerileriyle analiz edin.
- **Sınırsız Bahçe Yatakları**: Çok yıllı patojen baskısını takip edin.
- **Yazdırılabilir IPM Uyumluluk PDF'i**: Temiz pazar bahçesi ilaçlama defterleri dışa aktarın.
- **Çoklu Cihaz Bulut Senkronizasyonu**: İsteğe bağlı Google Giriş ve Firestore yedeklemesi.

## Gizlilik Garantisi
- Temel triage ve hesaplayıcılar yerel Room/DataStore depolamasında **%100 çevrimdışı** çalışır.
- **Reklam yok, takipçi SDK yok, zorunlu hesap duvarı yok**.
- Bkz. [PRIVACY_POLICY.tr.md](PRIVACY_POLICY.tr.md).
