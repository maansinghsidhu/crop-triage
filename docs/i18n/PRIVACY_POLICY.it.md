# Informativa sulla privacy — CropTriage (`com.northfield.croptriage`)

**Data di entrata in vigore:** 27 dicembre 2026
**Sviluppatore:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**Contatto di supporto:** maanindersinghsidhu@gmail.com

## 1. Architettura Offline-First e Dati Locali
CropTriage è progettato per funzionare completamente offline per il triage dei sintomi, i calcoli IPM e la registrazione dei trattamenti. Le aiuole, le diagnosi e gli spray sono memorizzati localmente sul dispositivo tramite Android Room e DataStore. Non raccogliamo né vendiamo i registri del tuo giardino.

## 2. Autorizzazione Fotocamera (`android.permission.CAMERA`)
L'accesso alla fotocamera viene richiesto solo quando apri la **Torcia Macro** per ispezionare la pagina inferiore delle foglie o catturare una foto di lesione. I fotogrammi video rimangono rigorosamente sul dispositivo a meno che tu non attivi esplicitamente il **Triage Fotografico IA**.

## 3. Servizi Pro Opzionali (Google Sign-In e Cloud Firestore)
- **Google Sign-In e Cloud Sync (Opzionale):** Se scegli di accedere tramite Google, il tuo UID Firebase e i record del giardino sono memorizzati nel tuo albero di documenti isolato (`/users/{uid}/...`) all'interno del database Firestore (`crop-triage`).
- **Triage Foto Gemini 2.5 Flash (Pro):** Quando tocchi esplicitamente **Cattura e analizza foglia**, la foto e la nota selezionate vengono inviate via HTTPS a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per restituire la diagnosi IPM strutturata.
- **Google Play Billing:** Gli abbonamenti e gli acquisti sono elaborati esclusivamente da Google Play Billing; Northfield Software LTD non riceve mai i dati della tua carta di pagamento.

## 4. Esportazione ed Eliminazione dei Dati
Puoi esportare il tuo registro in qualsiasi momento come CSV, testo semplice, JSON o PDF. Puoi eliminare qualsiasi record all'interno dell'app o richiedere la cancellazione completa dei dati sincronizzati nel cloud contattando `maanindersinghsidhu@gmail.com`.
