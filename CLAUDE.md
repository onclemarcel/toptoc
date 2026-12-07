# Top Toc / e-ChronoPlak's 1.96 — instructions pour Claude Code

Appli Android ludique de chronométrage de défis entre amis, en deux éditions construites par le même projet. Le chrono démarre au premier
mouvement du joueur (caméra frontale, zone centre-bas de l'image) et s'arrête au pic sonore
d'une frappe sur la table ou d'un objet qui tombe (micro). Une photo prise à l'arrêt sert de preuve.

Référence complète : `docs/plan-projet.md` (exigences EX-01 à EX-15, phases P0 à P7, UX).
Maquettes : canvas « Faster Than You & e-ChronoPlak's 1.96 — Maquettes » (Faster Than You = ancien nom de Top Toc) (lien dans `docs/README.md`).

## Cadre technique

- Kotlin, Jetpack Compose, Material 3 personnalisé (pas le look Material par défaut).
- Namespace du code : `fr.proms196.echronoplaks196`. minSdk 26, compileSdk et targetSdk 36.

## Deux éditions = deux product flavors (dimension `edition`)

| | `grandPublic` | `proms` |
| --- | --- | --- |
| Nom affiché | Top Toc (libre sur le Play Store au 04/12/2026 ; marques à vérifier) | e-ChronoPlak's 1.96 (`\'` pour l'apostrophe dans strings.xml) |
| applicationId | `fr.onclemarcel.toptoc` | `fr.proms196.echronoplaks196` |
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
2. Aucune permission `INTERNET`. Permissions dangereuses : seules `CAMERA` et `RECORD_AUDIO`, expliquées
   avant la demande. Seule permission normale autorisée : `VIBRATE` (aucune demande à l'utilisateur).
3. Règle de silence : l'appli n'émet aucun son ni vibration entre GO et l'arrêt du chrono. Le son
   et la vibration de GO (`AndroidGameFeedback.GO_DURATION_MS`) doivent être finis avant que l'écoute
   du micro commence (un téléphone qui vibre sur une table fait du bruit).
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
- Temps officiel arrondi au centième supérieur (règle de l'athlétisme) ; affichage en direct tronqué.
  Les résultats manuels comptent pour le record (avec la mention « Chrono manuel »).
- Parcours de jeu : l'écran découle de `GameState` (`ui/screens/GameApp.kt`), sans bibliothèque de navigation.
  Sons et vibrations passent par `GameFeedback` (vibreur Android, permission `VIBRATE`).
- Tests d'interface Compose sur la JVM avec Robolectric, dans `app/src/testDebug` (tournent dans `./gradlew build`).
- `compileSdk 36` bloque androidx.lifecycle à 2.10.x (2.11+ exige compileSdk 37).
- Petits commits, un sujet par commit ; ne jamais committer `local.properties` ni de clé de signature.
- Avant de déclarer une tâche finie : `./gradlew build` vert (compilation + tests + lint).

## Commandes

- Compiler : `./gradlew assembleGrandPublicDebug` ou `./gradlew assemblePromsDebug`
- Tests : `./gradlew test`
- Installer sur le téléphone branché : `./gradlew installGrandPublicDebug` / `installPromsDebug`
- Journaux : `adb logcat -s ChronoPlaks`

## Où on en est

P0 terminée : flavors `grandPublic`/`proms`, `game-core` (JUnit 5, Kover 100 % branché sur `check`),
CI `.github/workflows/ci.yml` (`./gradlew build :app:lintPromsDebug`). Toute tâche qui produirait
un AAB `proms` échoue volontairement (voir `app/build.gradle.kts`).
Dépôt : https://github.com/onclemarcel/toptoc.

P1 (parcours manuel) codée : machine à états complète dans `game-core`, 7 écrans Compose à styles
provisoires (accueil, installation, compte à rebours, GO, chrono, résultat, faux départ), départ et
arrêt manuels déclenchés au contact du doigt, tests d'interface EX-06, EX-09 et EX-11.
Mascottes en VectorDrawable dans `app/src/<édition>/res/drawable` (sources SVG dans `art/mascot/`).
Provisoire : pas de caméra (silhouette dessinée), bips `ToneGenerator`, record gardé en mémoire
pour la session seulement (Room en P5), faux départ atteignable seulement en P3.
Reste pour sortir de P1 : jouer une partie complète sur un vrai téléphone.
Ensuite : P2 (détection d'impact) et P3 (détection de mouvement), parallélisables.
