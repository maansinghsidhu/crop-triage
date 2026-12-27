# Politique de confidentialité — CropTriage (`com.northfield.croptriage`)

**Date d'entrée en vigueur :** 27 décembre 2026
**Développeur :** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Royaume-Uni
**Contact de support :** maanindersinghsidhu@gmail.com
**URL de la politique canonique :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. Architecture 100 % hors ligne et données locales
CropTriage est conçu pour fonctionner entièrement hors ligne pour le triage essentiel des symptômes, les calculs de dilution PBI bio, l'inspection macro CameraX et la journalisation des traitements par carré. Les carrés, diagnostics et programmes de pulvérisation sont stockés localement sur votre appareil à l'aide d'Android Room et DataStore. Nous ne collectons, ne vendons et ne partageons pas vos journaux de jardinage locaux avec des publicitaires ou des courtiers en données.

## 2. Autorisation de la caméra (`android.permission.CAMERA`)
L'accès à la caméra n'est demandé que lorsque vous ouvrez le **Réticule de Torche Macro** pour inspecter le dos des feuilles ou capturer la photo d'une lésion. Les images de prévisualisation restent strictement sur l'appareil et ne sont jamais téléchargées vers le cloud, sauf si vous déclenchez explicitement le **Triage Photo par IA**.

## 3. Services Pro optionnels (Google Sign-In, Cloud Firestore et Firebase AI Logic)
- **Connexion Google et synchronisation cloud (Optionnel) :** Si vous choisissez de vous connecter via Google Credential Manager, votre UID Firebase Auth et vos enregistrements de jardin sont stockés dans votre arborescence de documents isolée (`/users/{uid}/...`) au sein de notre base de données Cloud Firestore cloisonnée (`crop-triage`).
- **Triage photo par Gemini 2.5 Flash (Pro) :** Lorsque vous appuyez explicitement sur **Capturer & Analyser la Feuille**, la photo sélectionnée et la note de symptômes sont envoyées de manière sécurisée via HTTPS à Firebase AI Logic (`gemini-2.5-flash`) exclusivement pour retourner votre diagnostic PBI structuré.
- **Google Play Billing :** Les abonnements et achats à vie (`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`) sont traités exclusivement par Google Play Billing ; Northfield Software LTD ne reçoit jamais les informations de votre carte de paiement.

## 4. Exportation et suppression des données
Vous pouvez exporter votre registre à tout moment au format CSV, texte brut, JSON ou PDF. Vous pouvez supprimer n'importe quel enregistrement individuel dans l'application ou demander la suppression complète des données synchronisées dans le cloud en contactant `maanindersinghsidhu@gmail.com` ou en vous déconnectant et en effaçant les données locales de l'application.
