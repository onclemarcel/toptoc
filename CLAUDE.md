# Faster Than You / e-ChronoPlak's 1.96 — instructions pour Claude Code

Appli Android ludique de chronométrage de défis entre amis, en deux éditions construites par le même projet. Le chrono démarre au premier
mouvement du joueur (caméra frontale, zone centre-bas de l'image) et s'arrête au pic sonore
d'une frappe sur la table ou d'un objet qui tombe (micro). Une photo prise à l'arrêt sert de preuve.

Référence complète : `docs/plan-projet.md` (exigences EX-01 à EX-15, phases P0 à P7, UX).
Maquettes : canvas « Faster Than You & e-ChronoPlak's 1.96 — Maquettes » (lien dans `docs/README.md`).

## Cadre technique

- Kotlin, Jetpack Compose, Material 3 personnalisé (pas le look Material par défaut).
- Namespace du code : `fr.proms196.echronoplaks196`. minSdk 26, compileSdk et targetSdk 36.

## Deux éditions = deux product flavors (dimension `edition`)

| | `grandPublic` | `proms` |
| --- | --- | --- |
| Nom affiché | Faster Than You (nom de travail : déjà pris, à remplacer) | e-ChronoPlak's 1.96 (`\'` pour l'apostrophe dans strings.xml) |
| applicationId | `fr.onclemarcel.fasterthanyou` (provisoire, suivra le nouveau nom) | `fr.proms196.echronoplaks196` |
| Mascotte | réveil à bras | bock de bière |
| Avatars | catalogue tous publics (dont « Ado ») | catalogue de la bande (dont « Étudiant ») |
| Distribution | Play Store : `./gradlew bundleGrandPublicRelease` | hors Play : `./gradlew assemblePromsRelease` |
| `BuildConfig.ADULT_EDITION` | false | true |

- Tout le moteur, les détecteurs et les écrans vivent dans `app/src/main` et ne testent jamais l'édition
  sauf via `BuildConfig.ADULT_EDITION`, réservé aux rares différences de comportement.
- Ce qui diffère est dans `app/src/grandPublic` et `app/src/proms`, avec les MÊMES noms de fichiers
  (`app_name`, `mascot_*`, `ic_launcher`, `AvatarCatalog.kt`).
- Ne jamais produire d'AAB pour `proms`, ni l'envoyer sur la Play Console.
- L'APK `proms` est signé avec une clé dédiée, toujours la même, stockée hors du dépôt.
- Caméra : CameraX (`ImageAnalysis` 30 i/s, plan Y uniquement ; `ImageCapture` pour la photo).
- Micro : `AudioRecord` PCM 16 bits 48 kHz, source `UNPROCESSED` si dispo, sinon `VOICE_RECOGNITION`.
- Stockage local : Room. Pas de réseau.
- Tests : JUnit 5 pour la logique, Compose UI Test pour les écrans.

## Modules visés

- `game-core` : Kotlin pur (module JVM, aucune dépendance Android). Machine à états de la partie,
  calcul du temps, règles de faux départ. Couverture de tests 100 %.
- `motion-detector`, `impact-detector` : détecteurs isolés, testables sur des enregistrements
  rejoués (corpus dans `testdata/`).
- `app` : écrans Compose, retours son/vibration, accessibilité, câblage.

## Règles à ne jamais enfreindre

1. Une seule horloge : tout horodatage vient de `SystemClock.elapsedRealtimeNanos()` (ou d'un
   horodatage capteur dans la même base). Jamais de minuteur d'interface pour mesurer le temps.
2. Aucune permission `INTERNET`. Seules `CAMERA` et `RECORD_AUDIO`, expliquées avant la demande.
3. Règle de silence : l'appli n'émet aucun son entre GO et l'arrêt du chrono. Le son de GO doit
   être fini avant que l'écoute du micro commence.
4. Départ et arrêt manuels toujours disponibles (résultat marqué « manuel »).
5. Édition `proms` (thème soirée, adultes) : le bock ne boit jamais, ne se vide jamais et n'est
   jamais montré ivre ; aucun défi de consommation d'alcool (pas de « cul sec chronométré ») ;
   aucune marque de bière. Ces garde-fous restent même hors Play Store.
6. Accessibilité WCAG 2.2 AA : cibles ≥ 48 dp, contraste ≥ 4.5:1 pour le texte, libellés TalkBack,
   compte à rebours et résultat annoncés en région dynamique, mise en page valide à 200 % de police,
   respect du réglage « Supprimer les animations ».

## Identité visuelle

Style naïf et arrondi, fond clair, gros boutons en relief (rebord inférieur 4 dp plus foncé).
Polices OFL : Fredoka (titres), Nunito (textes), chiffres du chrono à chasse fixe.
Les couleurs vives ne servent jamais de couleur de texte :

| Rôle | Couleur |
| --- | --- |
| Texte | #3C3C3C sur #FFFFFF |
| Bouton principal | fond #58CC02, rebord #46A302, texte #3C3C3C |
| Chiffres, liens | #0A6FA8 |
| Fonds d'illustration | #1CB0F6 |
| Faux départ, record | fond #FFC800, texte #3C3C3C |
| Alerte | #C62828 |

Mascotte, une par édition, mêmes 8 humeurs (attend, s'assoupit, valide, trépigne, GO, retient son
souffle, triomphe, arbitre) : réveil à bras pour `grandPublic`, bock pour `proms`. En attendant les
animations Rive, utiliser des images statiques, nommées à l'identique dans les deux flavors.
12 avatars par édition, construits par calques (corps, tête, cheveux, couvre-chef, lunettes, objet).

## Conventions

- Identifiants de code en anglais ; textes d'interface en français, tous dans `strings.xml`
  (jamais en dur dans le code). Français seul en v1 : pas de `values-en` pour l'instant.
- Photo de preuve : gardée seulement si le joueur le demande, sinon effacée en quittant le résultat.
- Précision visée : 50 ms en v1 (EX-05), 10 ms plus tard.
- Petits commits, un sujet par commit ; ne jamais committer `local.properties` ni de clé de signature.
- Avant de déclarer une tâche finie : `./gradlew build` vert (compilation + tests + lint).

## Commandes

- Compiler : `./gradlew assembleGrandPublicDebug` ou `./gradlew assemblePromsDebug`
- Tests : `./gradlew test`
- Installer sur le téléphone branché : `./gradlew installGrandPublicDebug` / `installPromsDebug`
- Journaux : `adb logcat -s ChronoPlaks`

## Où on en est

Phase P0 (cadrage) : flavors `grandPublic`/`proms`, module `game-core` (JUnit 5, Kover 100 % branché
sur `check`) et CI `.github/workflows/ci.yml` (`./gradlew build :app:lintPromsDebug`) en place.
Toute tâche qui produirait un AAB `proms` échoue volontairement (voir `app/build.gradle.kts`).
Les SVG des mascottes sont dans `art/mascot/` : Android ne les accepte pas dans `res/`, ils seront
convertis en VectorDrawable (mêmes noms dans les deux flavors) en P1.
Dépôt : https://github.com/onclemarcel/fasterthanyou (CI verte depuis le 03/12/2026).
Reste pour sortir de P0 : trancher les questions ouvertes de `docs/plan-projet.md`.
Ensuite : P1 (parcours complet jouable avec boutons manuels).
