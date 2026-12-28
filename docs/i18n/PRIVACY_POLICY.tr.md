# Gizlilik Politikası — CropTriage (`com.northfield.croptriage`)

**Yürürlük Tarihi:** 27 Aralık 2026
**Geliştirici:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**Destek İletişim:** maanindersinghsidhu@gmail.com

## 1. Çevrimdışı Öncelikli Mimari ve Yerel Veriler
CropTriage; semptom triage, organik IPM seyreltme hesaplamaları, makro inceleme ve tek yataklı tedavi kayıtları için tamamen çevrimdışı çalışacak şekilde tasarlanmıştır. Bahçe yatakları, teşhisler ve ilaçlama programları cihazınızda Android Room ve DataStore kullanılarak yerel olarak saklanır. Yerel bahçe kayıtlarınızı üçüncü taraf reklamcılarla toplamıyor, satmıyor veya paylaşmıyoruz.

## 2. Kamera İzni (`android.permission.CAMERA`)
Kamera erişimi yalnızca yaprak altlarını incelemek veya lezyon fotoğrafı çekmek için **Makro Feneri**ni açtığınızda istenmektedir. Video önizleme kareleri, siz açıkça **YZ Fotoğraf Triage** başlatmadığınız sürece kesinlikle cihazda kalır.

## 3. İsteğe bağlı Pro Hizmetler (Google Giriş, Cloud Firestore ve Firebase AI Logic)
- **Google Giriş ve Bulut Senkronizasyonu (İsteğe Bağlı):** Google Credential Manager ile oturum açmayı seçerseniz, Firebase Kimlik Doğrulama UID'niz ve bahçe kayıtlarınız (`crop-triage`) bulut veritabanımızdaki izole kullanıcı belge ağacımızda (`/users/{uid}/...`) saklanır.
- **Gemini 2.5 Flash Fotoğraf Triage (Pro):** **Yaprağı Yakala ve Analiz Et** seçeneğine dokunduğunuzda, seçilen fotoğraf ve semptom notu, yapılı IPM teşhisinizi döndürmek amacıyla HTTPS üzerinden Firebase AI Logic (`gemini-2.5-flash`) servisine güvenli bir şekilde gönderilir.
- **Google Play Billing:** Abonelik ve ömür boyu satın alımlar yalnızca Google Play Billing tarafından işlenir; Northfield Software LTD ödeme kartı detaylarınızı asla almaz.

## 4. Veri Dışa Aktarma ve Silme
Günlüğünüzü istediğiniz zaman CSV, düz metin, JSON veya PDF olarak dışa aktarabilirsiniz. Uygulama içinde herhangi bir kaydı silebilir veya `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulut eşitlenmiş kayıtların tamamen silinmesini talep edebilirsiniz.
