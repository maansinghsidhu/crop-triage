# CropTriage — Registre de Ravageurs, Nutriments et PBI Biologique

**Diagnostiquez maladies et carences hors ligne avec la protection biologique intégrée (PBI) et les délais de récolte.**

CropTriage (`com.northfield.croptriage`) est un outil agronomique Android fonctionnant entièrement hors ligne, conçu pour les jardiniers amateurs, arboriculteurs et maraîchers. Il associe un **Arbre de Décision des Symptômes** déterministe pour **42 cultures et arbres fruitiers** à un **Atlas des Symptômes par Zone Foliaire**, des **Calculatrices de Dilution PBI avec intrants OMRI**, des **Comptes à Rebours de Délais Avant Récolte (DAR)** et un **Réticule Macro CameraX avec Torche** pour l'inspection des nuisibles au dos des feuilles.

## Fonctionnalités Clés

### Version Gratuite (100 % hors ligne, sans pub, sans connexion obligatoire)
- **Arbre de décision des symptômes** : Sépare les blocages de nutriments mobiles (`N`, `P`, `K`, `Mg`) des immobiles (`Ca`, `Fe`, `B`), des mildious et des ravageurs piqueurs-suceurs sur 42 cultures et fruitiers.
- **Atlas visuel par zone foliaire** : Touchez les zones supérieure/nouvelle, inférieure/ancienne ou tige/face inférieure pour visualiser chloroses, anneaux concentriques, feutrage blanc et protections anti-confusion.
- **Calculatrice de bouillie PBI biologique** : Dosages exacts en unités US (`gal / fl oz / c. à café`) et Métrique (`L / mL`) pour 12 intrants organiques OMRI avec fenêtres de sécurité vespérales pour les pollinisateurs.
- **Réticule macro avec torche (CameraX)** : Loupe macro intégrée de 1x-4x avec réticule millimétrique et gestion de la torche pour vérifier acariens et spores.
- **Registre des carrés et widget de récolte sûre** : Suivez les dates de levée du DAR avec notifications, widget Glance sur l'écran d'accueil et export en CSV et texte brut.

### CropTriage Pro (Google Play Billing v8)
- **Triage multimodal des lésions par Gemini 2.5 Flash** : Analysez des photos de feuilles, tiges et fruits avec des recommandations structurées OMRI et limites de DAR.
- **Carrés de potager et vergers illimités** : Enregistrez la pression saisonnière récurrente des pathogènes sur de multiples carrés et années.
- **PDF de conformité PBI imprimable** : Exportez des rapports de traitement et de levée de récolte propres pour les marchés maraîchers.
- **Synchronisation Cloud multi-appareil** : Connexion Google facultative et sauvegarde chiffrée dans Cloud Firestore avec cloisonnement par locataire.

## Garantie de Confidentialité
- Le triage principal, les calculatrices, le réticule de caméra et les journaux de culture fonctionnent **100 % hors ligne** dans le stockage local Room/DataStore.
- **Zéro publicité, zéro SDK de suivi, zéro mur de compte obligatoire**.
- La synchronisation cloud optionnelle et le triage photo par IA ne sont activés qu'à la demande explicite de l'utilisateur.
- Consultez la [Politique de confidentialité](PRIVACY_POLICY.md) ou la [Politique en ligne](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage).

## Compilation depuis le code source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
