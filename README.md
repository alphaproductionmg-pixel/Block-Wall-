# Block Wall — version web de test

Prototype jouable en mode paysage dans un navigateur : tourner le téléphone à l’horizontale puis ouvrir `index.html` ou servir ce dossier avec un serveur HTTP. Le jeu est une version web de test, pas une application Android. Les styles Tailwind et les polices sont chargés depuis des services externes et nécessitent une connexion.

Modes : solo contre l'ordinateur, deux ou quatre joueurs sur le même appareil. Sélectionnez une case indiquée pour avancer, ou une orientation de mur puis une intersection et confirmez. Ctrl/Cmd + Z annule le dernier coup.

## Tests

Avec Node.js 22 : `npm ci`, puis `npm test`. Les tests de navigateur utilisent `npx playwright install chromium` puis `npm run test:browser`. GitHub Actions exécute ces tests à chaque push et pull request. Ils couvrent une partie des règles, mais ne remplacent pas des tests visuels sur téléphone et navigateur.

## Publication GitHub Pages

Dans les paramètres du dépôt, sélectionner **Pages → Build and deployment → GitHub Actions**. Après fusion vers `main`, le workflow déploie la version web si les tests réussissent. Le déploiement ne se fait pas depuis une branche de travail.

## Application Android

Le projet natif se trouve dans [`quoridor-3d-futuriste-android/`](quoridor-3d-futuriste-android/README.md). Le workflow Android compile l'APK debug et exécute les tests Kotlin sur GitHub Actions.
