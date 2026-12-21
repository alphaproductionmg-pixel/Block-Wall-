# Wall Block — Android

Application Android native Kotlin et Jetpack Compose, hors ligne, sans WebView ni permission réseau. Android 8.0 (API 26) minimum. Le jeu utilise le mode paysage, avec le plateau au centre et les joueurs de part et d’autre. Deux modes : solo contre l'ordinateur et deux joueurs sur le même appareil. Les boutons en haut permettent de choisir la difficulté et les murs illimités ou limités à dix par joueur. Les pions se choisissent directement dans chaque panneau. Le pion peut sauter un adversaire et les murs ne doivent couper aucun chemin.

## Ouvrir et exécuter

1. Installer Android Studio récent, le JDK 17 et le SDK Android 34.
2. Choisir **Open**, puis sélectionner ce dossier `quoridor-3d-futuriste-android` (pas le dossier parent).
3. Laisser Gradle synchroniser les dépendances ; ce premier téléchargement nécessite Internet.
4. Démarrer un émulateur ou connecter un appareil Android avec le débogage USB, puis cliquer sur **Run**.

## APK de test

Dans Android Studio, choisir **Build → Build Bundle(s) / APK(s) → Build APK(s)**. L'APK debug se trouve dans `app/build/outputs/apk/debug/app-debug.apk`. En ligne de commande : `./gradlew assembleDebug` (Windows : `gradlew.bat assembleDebug`).

Pour les tests unitaires : `./gradlew testDebugUnitTest`. GitHub Actions lance ces tests et construit un APK disponible dans les artefacts du workflow, si celui-ci réussit. L'APK debug est destiné aux essais ; il ne s'agit pas d'une version de production signée.

## Utilisation

Choisir un mode, toucher une case lumineuse ou choisir « Poser Mur », éventuellement pivoter le mur, puis toucher une intersection pour le poser. Le bouton Annuler le coup revient en arrière ; en solo il revient avant le tour de l'ordinateur. Le son peut être coupé. Le réglage Android d'échelle d'animation à zéro désactive les animations du jeu.

Police Chakra Petch sous licence SIL Open Font License 1.1 (voir `OFL-ChakraPetch.txt`).

Les scores sont conservés sur l’appareil. L’historique est lié à la partie en cours. Les graphismes et contrôles sont une adaptation native Compose du fichier web fourni, et non un WebView.
