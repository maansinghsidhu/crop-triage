# Datenschutzrichtlinie — CropTriage (`com.northfield.croptriage`)

**Gültigkeitsdatum:** 27. Dezember 2026
**Entwickler:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**Support-Kontakt:** maanindersinghsidhu@gmail.com

## 1. Offline-First-Architektur & Lokale Daten
CropTriage ist so konzipiert, dass es für die Symptom-Triage, Bio-IPM-Berechnungen und Beetprotokolle vollständig offline läuft. Gartenbeete, Diagnosen und Spritzpläne werden lokal mittels Android Room und DataStore gespeichert. Wir sammeln oder verkaufen Ihre lokalen Gartenprotokolle nicht.

## 2. Kameraberechtigung (`android.permission.CAMERA`)
Der Kamerazugriff wird nur angefordert, wenn Sie die **Makro-Taschenlampe** öffnen, um Blattunterseiten zu inspizieren oder ein Läsionsfoto aufzunehmen. Videobilder verbleiben streng auf dem Gerät, es sei denn, Sie starten explizit die **KI-Foto-Triage**.

## 3. Optionale Pro-Dienste (Google-Login & Cloud Firestore)
- **Google-Login & Cloud-Sync (Optional):** Wenn Sie sich über Google anmelden, werden Ihre Firebase-Auth-ID und Gartenprotokolle in Ihrem isolierten Benutzerbaum (`/users/{uid}/...`) in unserer Firestore-Datenbank (`crop-triage`) gespeichert.
- **Gemini 2.5 Flash Foto-Triage (Pro):** Wenn Sie **Blatt aufnehmen & analysieren** antippen, werden das Foto und die Notiz sicher via HTTPS an Firebase AI Logic (`gemini-2.5-flash`) gesendet, um Ihre IPM-Diagnose zu erhalten.
- **Google Play Billing:** Abonnements und Käufe werden ausschließlich von Google Play abgewickelt; Northfield Software LTD erhält niemals Ihre Zahlungskartendaten.

## 4. Datenexport & Löschung
Sie können Ihr Protokoll jederzeit als CSV, Text, JSON oder PDF exportieren. Sie können Einträge in der App löschen oder die vollständige Löschung cloud-synchronisierter Daten per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
