# Top Toc & e-ChronoPlak's 1.96 — Plan de projet & UX

Dec 3, 2026 · @OncleMarcel

## Résumé

Top Toc et e-ChronoPlak's 1.96 sont deux éditions d'un même chronomètre de défis sur Android : le chrono part au premier mouvement du joueur (caméra frontale) et s'arrête quand la main ou l'objet frappe la table (micro). Une photo prise à l'arrêt sert de preuve entre amis. Le cahier des charges du 28/07/2022 est repris tel quel sur le fond ; ce document le rend vérifiable, découpé en 8 phases à critères de sortie mesurables.

Ce qui change par rapport au CDC 2022 :

- **Exigences chiffrées** : chaque « shall » devient une exigence EX-xx avec un test et un seuil.
- **Faux départ** : tout mouvement pendant le compte à rebours est détecté et annoncé, ce qui rend le défi équitable.
- **Accessibilité** : retours visuels, sonores et vibrants redondants, et départ/arrêt manuels de secours.
- **Style graphique** : « similaire à 5 Second Rule » devient un style naïf et arrondi, avec une mascotte par édition (réveil à bras pour Top Toc, bock pour e-ChronoPlak's) et des avatars de joueurs ; copier l'habillage d'une autre appli exposerait à un refus Google Play.
- **Confidentialité** : tout le traitement caméra/micro se fait sur le téléphone, sans connexion Internet en v1.

Choix techniques : Kotlin + Jetpack Compose, CameraX pour la caméra frontale, AudioRecord pour le micro brut, cible Android 16 (API 36), minimum Android 8 (API 26). Développement sous Windows avec Android Studio et Claude Code.

## Deux éditions, un seul projet

Un seul projet Android produit les deux éditions grâce aux variantes de build Gradle (product flavors) : le moteur, les détecteurs et les écrans sont communs, seules l'identité et les avatars changent.

|  | Top Toc | e-ChronoPlak's 1.96 |
| --- | --- | --- |
| Variante Gradle | `grandPublic` | `proms` |
| Identifiant d'appli | `fr.onclemarcel.toptoc` (définitif après publication) | `fr.proms196.echronoplaks196` |
| Public | Tous publics | Groupe d'amis adultes |
| Mascotte | Réveil à bras | Bock de bière |
| Avatars | Catalogue tous publics, dont l'ado | Catalogue de la bande, dont l'étudiant |
| Distribution | Play Store (AAB, test fermé de 14 jours) | Hors Play Store (APK signé ou Firebase App Distribution) |

- Dossiers : `app/src/main` pour le commun, `app/src/grandPublic` et `app/src/proms` pour ce qui diffère. Les fichiers portent les mêmes noms dans les deux dossiers (`app_name`, `mascot_idle`, `AvatarCatalog.kt`), et le code commun ne sait pas quelle édition il construit.
- `BuildConfig.ADULT_EDITION` sert pour les rares différences de comportement ; tout le reste passe par les ressources.
- Les deux identifiants d'appli diffèrent : les éditions cohabitent sur un même téléphone.
- Commandes : `./gradlew bundleGrandPublicRelease` pour le Play Store, `./gradlew assemblePromsRelease` pour l'APK privé.
- L'APK privé doit toujours être signé avec la même clé, sinon les mises à jour ne s'installent pas par-dessus.
- Vérification des développeurs Android : obligatoire hors Play Store dans 4 pays depuis septembre 2026, étendue au monde entier en 2027. L'édition privée devra alors être enregistrée, par exemple avec un compte à distribution limitée pour amateurs.

## Exigences testables

Chaque exigence porte un identifiant repris dans les tests et les critères de phase. Les seuils sont des propositions à valider en phase 0.

| ID | Exigence | Origine CDC | Vérification |
| --- | --- | --- | --- |
| EX-01 | Le chrono démarre au premier mouvement détecté dans la zone centre-bas de l'image caméra frontale | Synopsis, Important 1 | Corpus de 50 vidéos : ≥ 95 % de départs détectés, retard ≤ 1 image (33 ms à 30 i/s) |
| EX-02 | Un mouvement hors zone (tête, épaules, passant en arrière-plan) ne déclenche pas le chrono | Important 1 | 20 vidéos pièges : 0 déclenchement |
| EX-03 | Le chrono s'arrête sur le pic sonore d'une frappe sur la table ou d'un objet qui tombe | Synopsis, F6 | Corpus de 100 frappes : ≥ 95 % détectées, écart ≤ 10 ms vs pic réel |
| EX-04 | Le bruit ambiant (foule, musique, conversation) ne déclenche pas l'arrêt | Important 2 | 10 min de musique à 70 dB(A) + 10 min de brouhaha : ≤ 1 faux arrêt |
| EX-05 | Précision globale du temps affiché | (ajout) | Comparaison à une vidéo 240 i/s : écart ≤ 50 ms sur 30 essais (v1) ; objectif 10 ms dans une version ultérieure |
| EX-06 | Le compte à rebours signale l'état « prêt » puis « go » par l'image, le son et la vibration | F4 | Test manuel + test UI automatisé |
| EX-07 | Un mouvement pendant le compte à rebours provoque un faux départ annoncé | (ajout) | 10 essais provoqués : 10 faux départs signalés |
| EX-08 | Une photo est prise à l'arrêt du chrono et affichée en fond du résultat ; elle n'est conservée que si le joueur le demande | F6, F7 | Photo présente dans 100 % des parties terminées, prise ≤ 300 ms après l'arrêt ; photo non gardée effacée en quittant le résultat |
| EX-09 | L'écran résultat propose « Rejouer » et « Accueil » | F7 | Test UI |
| EX-10 | Une aide au placement indique si la zone centre-bas est bien cadrée | F3 | 5 testeurs se placent seuls en ≤ 30 s |
| EX-11 | Départ et arrêt manuels disponibles en secours (bouton, appui long) | (ajout, accessibilité) | Test UI + TalkBack |
| EX-12 | Conformité WCAG 2.2 niveau AA sur les écrans (contraste, tailles, libellés) | (ajout) | Accessibility Scanner : 0 erreur ; audit TalkBack complet |
| EX-13 | Aucune donnée ne quitte le téléphone ; pas de permission INTERNET en v1 | (ajout) | Lecture du manifeste fusionné + test réseau coupé |
| EX-14 | Appli publiable sur Google Play (API 36, AAB signé, fiche complète) | Important 3 | Passage de l'examen Play Console sans rejet |
| EX-15 | Identité graphique originale, naïve et ludique, avec mascotte animée et 12 avatars | Important 4 | Revue de maquettes validée par le chef de projet |

## Architecture technique

La pièce centrale est une horloge unique : chaque événement (image caméra, échantillon audio, appui écran) est daté sur `SystemClock.elapsedRealtimeNanos`, et le temps affiché est la différence entre l'horodatage du départ et celui de l'arrêt. Le temps n'est donc jamais mesuré par un minuteur d'interface, qui dérive.

Modules, chacun testable seul :

- **game-core** (Kotlin pur, sans Android) : machine à états de la partie, calcul du temps, règles de faux départ. 100 % couvert par tests unitaires.
- **motion-detector** : analyse CameraX `ImageAnalysis` à 30 i/s, plan Y (luminance) seul, zone d'intérêt centre-bas réduite à 64×48 pixels. Différence d'images + seuil adaptatif calibré pendant le compte à rebours (le joueur est immobile, on mesure donc le bruit du capteur). Déclenchement si la part de pixels changés dépasse le seuil sur 2 images consécutives ; l'horodatage retenu est celui de la première.
- **impact-detector** : `AudioRecord` en PCM 16 bits, 48 kHz, source `UNPROCESSED` si disponible (sinon `VOICE_RECOGNITION`, sans contrôle automatique de gain). Fenêtres de 2,5 ms. Un impact = énergie courte > énergie de fond (moyenne glissante 500 ms) + 18 dB, montée en < 5 ms, contenu large bande (flux spectral au-dessus de 2 kHz). La musique et la foule montent lentement et sont filtrées par ce critère. L'horodatage est corrigé de la latence d'entrée grâce à `AudioRecord.getTimestamp()`.
- **proof-camera** : à l'arrêt, capture `ImageCapture` en caméra frontale ; repli sur la dernière image d'analyse si la capture dépasse 300 ms.
- **ui** (Jetpack Compose) : écrans, animations, retours sonores et haptiques, accessibilité.
- **storage** : historique local (Room) des temps, et des seules photos que le joueur a choisi de garder ; effaçable par l'utilisateur.

Permissions : `CAMERA` et `RECORD_AUDIO` uniquement, demandées au premier lancement de partie avec une explication en clair ; plus `VIBRATE`, permission normale accordée sans demande, pour les vibrations (décision du 07/12/2026). Écran maintenu allumé pendant la partie. Orientation portrait verrouillée.

Un **mode banc d'essai** caché (7 appuis sur le numéro de version) affiche en direct le niveau sonore, le seuil, la zone d'intérêt et le score de mouvement, et enregistre les sessions pour enrichir les corpus de test.

## Phases et jalons

Le projet avance en 8 phases ; aucune ne démarre tant que le critère de sortie de la précédente n'est pas démontré. Les phases 2 et 3 (son et mouvement) sont indépendantes et peuvent être menées en parallèle. Durées indicatives pour un développeur seul assisté par Claude Code.

&#91;embedded content: feuille de route · 8 phases et leurs critères de sortie\]

**P0 — Cadrage** (1 semaine)

- Livrables : réponses aux questions ouvertes, seuils EX-xx validés, dépôt Git, projet Android avec ses deux variantes (grandPublic, proms) qui compile, intégration continue (build + tests à chaque commit).
- Sortie : `gradlew build` vert sur la CI ; ce document validé.

**P1 — Parcours manuel** (1 à 2 semaines)

- Livrables : game-core complet, tous les écrans en Compose avec styles provisoires, départ et arrêt par boutons uniquement.
- Sortie : une partie complète jouable à la main sur téléphone ; tests unitaires game-core 100 % ; tests UI du parcours (EX-06, EX-09, EX-11).

**P2 — Détection d'impact** (2 semaines)

- Livrables : impact-detector isolé, corpus audio (frappes de main, cube posé, objets variés, musique, foule) enregistré sur 3 téléphones, banc de test qui rejoue le corpus.
- Sortie : EX-03 et EX-04 atteints sur le corpus.

**P3 — Détection de mouvement** (2 semaines)

- Livrables : motion-detector isolé, corpus vidéo (lumière forte, faible, contre-jour, néon 50 Hz, arrière-plan animé), banc de test qui rejoue le corpus.
- Sortie : EX-01, EX-02 et EX-07 atteints sur le corpus.

**P4 — Intégration et précision** (1 semaine)

- Livrables : détecteurs branchés sur game-core, horloge commune, mode banc d'essai.
- Sortie : EX-05 démontré (30 essais filmés à 240 i/s, écart ≤ 50 ms).

**P5 — Photo de preuve et résultats** (1 semaine)

- Livrables : capture à l'arrêt, écran résultat avec photo et bouton « Garder la photo », historique local, partage de l'image résultat via la feuille de partage Android.
- Sortie : EX-08 vérifié ; aucune permission INTERNET dans le manifeste fusionné (EX-13).

**P6 — UX finale et accessibilité** (2 semaines)

- Livrables : identité graphique, mascotte animée, 12 avatars, icône, animations, sons, aide au placement, écrans de permission, textes en français (traductions possibles plus tard via `strings.xml`).
- Sortie : EX-10, EX-12, EX-15 ; test avec 5 personnes dont au moins une utilisatrice de TalkBack ou de grandes polices.

**P7 — Bêta fermée et publication** (3 semaines minimum)

- Livrables : AAB Top Toc signé, APK e-ChronoPlak's signé et distribué à la bande, fiche Play Store, politique de confidentialité, test fermé de 14 jours avec au moins 12 testeurs.
- Sortie : EX-14 ; accès production accordé ; appli en ligne.

Total indicatif : 11 à 14 semaines selon que P2 et P3 sont menées en parallèle ou l'une après l'autre, dont 2 semaines incompressibles de test fermé.

## Conception UX

Le joueur regarde son téléphone posé à environ un mètre, les mains occupées : l'interface doit se lire de loin et se comprendre sans toucher l'écran entre « Démarrer » et le résultat. Toute information importante passe par au moins deux canaux parmi l'image, le son et la vibration.

### Écrans

Le parcours reprend les 5 vignettes du CDC 2022, complétées par l'écran de faux départ.

&#91;embedded content: parcours d'une partie · 7 états, faux départ compris\]

Le faux départ ramène à l'installation ; entre GO et le résultat, seuls la caméra et le micro font avancer la partie.

| Écran | Ce que voit le joueur | Ce qu'il entend ou ressent | Actions |
| --- | --- | --- | --- |
| Accueil | Logo, gros bouton « Nouvelle partie », meilleur temps personnel | — | Nouvelle partie, Historique, Réglages |
| Installation | Image caméra avec gabarit de la zone centre-bas ; bandeau « Zone OK » (coche) ou « Recule un peu » (flèche) | Bip doux quand la zone devient correcte | Démarrer (actif seulement si zone OK) |
| Compte à rebours | Chiffre géant 10 → 1, consigne « Ne bouge plus » | Bip à chaque seconde, voix optionnelle | Annuler (appui long) |
| Prêt | Mot « GO » plein écran, consigne « Ton premier mouvement lance le chrono » | Son aigu + vibration longue | Départ manuel (secours) |
| Chrono | Temps en très grand, centièmes, chiffres à chasse fixe | Silence total (voir règle ci-dessous) | Stop manuel (appui n'importe où) |
| Résultat | Photo de preuve en fond assombri, temps en surimpression, badge « Record ! » le cas échéant | Fanfare courte + vibration | Rejouer, Garder la photo, Partager, Accueil |
| Faux départ | Icône carton jaune, « Faux départ ! Tu as bougé trop tôt » | Son « buzzer » + double vibration | Recommencer |

**Règle de silence** : l'appli n'émet aucun son entre « GO » et l'arrêt, sinon son propre haut-parleur pourrait déclencher la détection d'impact. Le son et la vibration de « GO » doivent être terminés avant que le micro ne commence à écouter : un téléphone qui vibre sur une table fait du bruit.

### Identité ludique

Style naïf et arrondi, sur fond clair : aplats de couleur sans dégradé, formes rondes, gros boutons en relief, micro-animations élastiques. On reprend la grammaire visuelle des applis comme Duolingo, jamais leurs éléments (mascotte, police, couleurs exactes).

#### Les mascottes : réveil et bock

Chaque édition a sa mascotte, avec les mêmes 8 humeurs : un réveil à deux cloches pour Top Toc, un bock à anse coiffé de sa mousse pour e-ChronoPlak's. Chacune a des bras, des jambes et un visage expressif, accompagne chaque écran. Son attitude dit au joueur ce qui se passe, sans texte. Son nom reste à choisir.

Garde-fou, conservé même hors Play Store : le bock ne boit jamais, ne se vide jamais et n'est jamais montré ivre, et aucune marque de bière n'apparaît. Google Play interdit de présenter favorablement la consommation excessive ou en compétition.

| Moment | Comportement (réveil / bock) |
| --- | --- |
| Accueil | Attend en tapotant du pied, regarde une montre-bracelet (gag) |
| Inactivité > 30 s | S'assoupit, sa mousse retombe, petites bulles « Zzz » |
| Installation | Fait des gestes « recule », « avance » ; pouce levé quand la zone est bien cadrée |
| Compte à rebours | Trépigne, ses bulles s'agitent |
| GO | Bras levés, il sonne de toutes ses cloches / sa mousse jaillit (son terminé avant que le micro écoute) |
| Chrono en cours | Retient son souffle, joues gonflées, dans un coin de l'écran |
| Résultat | Applaudit ; temps lent : s'assoupit, pour taquiner gentiment |
| Nouveau record | Triomphe, confettis |
| Faux départ | En arbitre, brandit un carton jaune |

Réalisation : animation vectorielle avec Rive, dont le moteur gère nativement une machine à états (un état par moment ci-dessus) et dont le module Android est open source. Lottie est l'alternative. Pour TalkBack, la mascotte est décorative : l'état est toujours annoncé par un texte. Avec « Supprimer les animations », elle prend une pose fixe par état.

#### Les avatars des joueurs

Chaque joueur choisit un avatar prédéfini, affiché sur sa carte résultat, dans l'historique et, en phase 2, dans les tournois. Tous les avatars sont construits à partir des mêmes calques (corps, tête, cheveux, couvre-chef, lunettes, objet en main, fond) : le futur créateur d'avatar réutilisera exactement ces pièces.

| Avatar | Accessoires signature |
| --- | --- |
| Ado (grand public) / Étudiant (privée) | Casquette à l'envers, sweat à capuche, chewing-gum |
| Mamie / papy | Lunettes au bout du nez, tricot ou canne à pompon |
| Chat | Pelote de laine, moustaches qui frétillent |
| Panda | Tige de bambou, air ensommeillé |
| Martien | Antennes à ressort, pistolet à bulles |
| Savant fou | Cheveux électriques, éprouvette fumante |
| Mécano | Clé à molette géante, trace de cambouis sur la joue |
| Costard-cravate | Attaché-case, cravate qui s'envole |
| Surfeur | Énorme mèche blonde, planche sous le bras |
| Rappeur | Grosse chaîne dorée, micro |
| Baroudeur | Baluchon au bout d'un bâton, chapeau cabossé |
| Chevalier | Casque à plumeau, épée en bois |

- Couleur de peau et de cheveux réglable sur chaque avatar humain.
- Caricatures affectueuses : chaque personnage doit pouvoir faire rire la personne qui lui ressemble.
- Accessoires loufoques déjà disponibles sur les avatars prédéfinis : couronne en carton, nez de clown, moustache en guidon, monocle, lunettes-étoiles, bouée canard, casque à hélice, cape.

#### Couleurs, typographie, boutons

Les couleurs vives servent de fonds et d'illustrations ; le texte reste foncé. Contrastes calculés selon WCAG 2.2.

| Rôle | Couleur | Usage et contraste |
| --- | --- | --- |
| Fond | #FFFFFF | — |
| Texte principal | #3C3C3C | 11:1 sur blanc |
| Action principale (GO, Démarrer) | #58CC02 (vert vif) | Fond de bouton, texte #3C3C3C : 5,3:1 |
| Titres verts | #2B8A00 | 4,4:1 sur blanc, grands textes uniquement |
| Information, chiffres du chrono | #0A6FA8 (bleu foncé) | 5,5:1 sur blanc |
| Fonds d'illustration | #1CB0F6 (bleu vif) | Jamais en texte ; texte #3C3C3C dessus : 4,5:1 |
| Faux départ, record | #FFC800 (jaune) | Fond du carton et du badge, texte #3C3C3C : 7,1:1 |
| Alerte | #C62828 | 5,6:1 sur blanc |

- Polices sous licence libre OFL : Fredoka pour les titres, Nunito pour les textes, chiffres du chrono à chasse fixe.
- Boutons en relief : rebord inférieur de 4 dp d'une teinte plus foncée ; le bouton s'enfonce à l'appui.
- Animations élastiques de 400 ms au plus, jamais plus de 3 flashs par seconde.
- Un thème sombre reste proposé dans les réglages.

### Accessibilité

- Contrastes WCAG 2.2 AA minimum (voir tableau) ; aucune information portée par la couleur seule : la zone OK a une coche et un texte, le faux départ une icône.
- Cibles tactiles ≥ 48 dp ; boutons principaux pleine largeur en bas de l'écran, atteignables au pouce.
- Mise en page valide jusqu'à 200 % de taille de police système.
- TalkBack : chaque bouton a un libellé ; le compte à rebours, le départ et le résultat sont annoncés comme régions dynamiques.
- Option « compte à rebours vocal » (synthèse vocale) pour les personnes qui ne voient pas l'écran de loin.
- Départ et arrêt manuels toujours disponibles, pour les joueurs qui ne peuvent pas frapper la table ou dans un lieu trop bruyant ; le résultat porte alors la mention « manuel ».
- Respect du réglage système « Supprimer les animations ».
- Vocabulaire simple, tutoiement, phrases de 8 mots maximum à l'écran pendant le jeu.

## Plan de test

Les détecteurs se testent sur des enregistrements rejouables, pas à la main : chaque réglage de seuil est rejoué sur tout le corpus en quelques secondes, et une régression se voit immédiatement.

| Niveau | Quoi | Outil | Quand | Exigences |
| --- | --- | --- | --- | --- |
| Unitaire | game-core : états, temps, faux départ | JUnit 5 sur PC | À chaque commit (CI) | EX-07, EX-09 |
| Banc audio | impact-detector sur le corpus WAV annoté (instant du pic à la ms) | JUnit + fichiers WAV | À chaque commit (CI) | EX-03, EX-04 |
| Banc vidéo | motion-detector sur séquences d'images annotées | JUnit + images YUV extraites | À chaque commit (CI) | EX-01, EX-02 |
| Interface | Parcours complet, libellés, états des boutons | Compose UI Test sur émulateur | Chaque jour (CI) | EX-06, EX-09, EX-11 |
| Précision | Temps de l'appli vs vidéo 240 i/s d'un second téléphone | Protocole manuel, 30 essais | Fin de P4, puis avant chaque version | EX-05 |
| Appareils | 3 téléphones minimum : un entrée de gamme, un milieu, un haut de gamme | Manuel | Fin de P4 et P6 | EX-01 à EX-08 |
| Accessibilité | Contrastes, cibles, libellés, police 200 %, TalkBack | Accessibility Scanner + test humain | Fin de P6 | EX-12 |
| Terrain | Parties réelles en salon, café, soirée avec musique | Testeurs de la bêta | P7 | Toutes |

Corpus à constituer dès P2/P3, sur au moins 3 téléphones :

- Audio : 100 frappes (main à plat, poing, cube, gobelet, téléphone posé sur table bois, verre, plastique), 10 min de musique, 10 min de brouhaha, applaudissements et claquements de porte comme pièges.
- Vidéo : 50 départs réels, 20 séquences pièges (joueur qui parle, cligne, se gratte la tête, passant derrière), 4 éclairages.

## Publication Play Store

Le chemin critique est le test fermé : un compte développeur personnel créé après le 13/11/2023 doit faire tester l'appli par au moins 12 testeurs inscrits sans interruption pendant 14 jours avant de demander l'accès production. Recruter 15 à 20 testeurs dès P5 pour absorber les désistements.

- [ ] Compte développeur Google Play personnel (25 $ une fois) et vérification d'identité — à lancer en P0, la vérification peut prendre plusieurs jours
- [x] Play Store : aucune appli « Top Toc » (vérifié le 04/12/2026 ; « TopTop » et « TocToc » existent)
- [ ] Vérifier que « Top Toc » n'est pas une marque déposée (INPI, EUIPO) avant la première publication : l'identifiant `fr.onclemarcel.toptoc` devient alors définitif
- [ ] `targetSdk = 36` (Android 16), exigé pour toute nouvelle appli depuis le 31/08/2026
- [ ] Bundle `.aab` signé, Play App Signing activé, clé d'envoi sauvegardée hors du PC
- [ ] Politique de confidentialité publiée à une URL publique (même sans collecte : expliquer l'usage local de la caméra et du micro)
- [ ] Formulaire « Sécurité des données » : aucune donnée collectée ni partagée
- [ ] Questionnaire de classification du contenu (IARC)
- [ ] Public cible de Top Toc : 13 ans et plus recommandé ; viser les enfants impose les règles « Familles », plus strictes sur caméra et micro. La variante proms n'est jamais envoyée sur la Play Console
- [ ] Fiche : icône 512×512, bannière 1024×500, 4 à 8 captures d'écran, description courte (80 caractères) et longue, en français
- [ ] Test interne (jusqu'à 100 testeurs, sans examen) pour les itérations rapides
- [ ] Test fermé : 12 testeurs minimum pendant 14 jours consécutifs, avec retours collectés
- [ ] Demande d'accès production, en décrivant les retours de test et les corrections faites
- [ ] Publication en production, déploiement progressif à 20 % puis 100 %

## Phase 2 : jeux et concours entre amis

La v1 sait détecter un départ, une frappe et prendre une photo ; la phase 2 réutilise ces briques pour des modes de soirée. Les quatre premiers modes ne demandent ni Internet ni nouvelle permission et sont à traiter en priorité.

| Mode | Principe | Briques réutilisées | Effort |
| --- | --- | --- | --- |
| Cartes défis | Tirage d'un défi au hasard (empiler 10 pièces, plier un tee-shirt, écrire son nom de la main gauche, finir un cube…) ; paquets thématiques soirée, vacances, bureau ; jamais de défi de boisson | Tout le parcours v1 | Faible |
| Stop à 10 secondes | Le chrono part au mouvement mais reste caché ; il faut frapper la table au moment où l'on pense que 10,00 s sont passées. Le plus proche gagne | Détections v1, écran masqué | Faible |
| Dégaine | Signal à un instant aléatoire, frapper la table le plus vite possible : mesure du temps de réaction, frappe avant le signal = éliminé | Détection d'impact, faux départ | Faible |
| Tournoi de soirée | Saisie des prénoms, passages à tour de rôle sur un téléphone, classement en direct, finale entre les 2 meilleurs | game-core, historique | Moyen |
| Relais d'équipe | Chaque frappe passe le relais au coéquipier suivant, chrono cumulé par équipe | Détections v1 enchaînées | Moyen |
| Handicap entre amis | Bonus de temps réglable par joueur pour équilibrer les parties entre joueurs de niveaux différents | game-core | Faible |
| Ralenti de l'arrivée | Rejeu au ralenti des 2 dernières secondes comme preuve, en plus de la photo | Mémoire tampon d'images caméra | Moyen |
| Défi par image | Carte résultat partageable avec le défi et le temps à battre (« Bats mon temps ! ») | Photo de preuve, partage Android | Faible |
| Duel à 2 téléphones | Deux joueurs face à face, départ synchronisé en Bluetooth/Wi-Fi local, premier arrivé gagne | Tout, + connexion locale | Élevé |
| Classements entre amis | Groupes privés, records partagés en ligne | Historique + serveur | Élevé |
| Créateur d'avatar | Mini-atelier pour composer son avatar : morphologie, coiffure, tenue et accessoires loufoques à débloquer (par exemple en battant ses records) | Calques des avatars prédéfinis | Moyen |

Les deux derniers modes changent le profil de l'appli : permissions supplémentaires (appareils à proximité, Internet), données personnelles à déclarer et, pour les classements, un serveur à héberger. Ils méritent un cadrage séparé.

## Risques et questions ouvertes

Le risque principal est la fiabilité de la détection d'impact dans un lieu bruyant ; c'est pourquoi P2 vient tôt et l'arrêt manuel existe dès P1.

| Risque | Effet | Parade |
| --- | --- | --- |
| Micro traité par le fabricant (réduction de bruit, gain automatique) | Pics écrasés, frappes ratées | Source `UNPROCESSED` quand elle existe ; tests sur 3 marques ; seuil calibré au compte à rebours |
| Faible lumière ou néon qui scintille | Faux départs ou départ tardif | Seuil adaptatif, exiger 2 images consécutives, conseil « plus de lumière » à l'installation |
| Caméra limitée à 15 i/s sur entrée de gamme | Précision de départ dégradée (67 ms) | Afficher la cadence en mode banc d'essai ; documenter la précision réelle |
| Recrutement des 12 testeurs | Publication retardée | Recruter dès P5, viser 15 à 20 |
| Ressemblance graphique avec une autre appli | Rejet ou retrait du Play Store | Identité propre (EX-15), aucun élément repris |
| Variante proms envoyée par erreur sur le Play Store | Refus, voire suspension du compte développeur | Seule la tâche bundleGrandPublicRelease produit des AAB ; contrôle de l'identifiant d'appli avant chaque envoi ; le bock garde ses garde-fous (ne boit jamais, jamais ivre) |

Décisions de P0 (03/12/2026) :

- [x] **Nom** : « Faster Than You » étant déjà pris (jeu de course), l'édition grand public s'appelle **Top Toc** : « top » du départ, « toc » de la frappe qui arrête le chrono. Le nom se prononce dans toutes les langues. Libre sur le Play Store au 04/12/2026 ; marques à vérifier avant publication.
- [x] **Langue** : français seul en v1. Tous les textes restent dans `strings.xml` pour ajouter d'autres langues plus tard.
- [x] **Précision** : 50 ms pour les premières versions (EX-05), 10 ms souhaité ensuite. À 30 i/s, une image dure 33 ms : viser 10 ms demandera une caméra plus rapide (120 i/s ou plus, selon les téléphones).
- [x] **Monétisation** : aucune. Gratuite, sans publicité, sans permission INTERNET.
- [x] **Compte développeur** : personnel. Le test fermé de 14 jours avec 12 testeurs est donc obligatoire.
- [x] **Photos** : conservées sur demande. Après chaque essai, le joueur peut garder la photo (sa meilleure victoire ou la plus délirante) ; sinon elle est effacée en quittant l'écran résultat.
