# Wall Games

Le menu principal donne accès à Wall Block, Bomb Wall et Portal Quoridor. Ouvrir `index.html` ou servir ce dossier avec un serveur HTTP. Les trois jeux web utilisent Tailwind et des polices externes : une connexion est nécessaire pour leur apparence prévue. Les deux jeux supplémentaires reprennent les fichiers HTML fournis.

L’application Android est native (Kotlin/Compose/Canvas) et fonctionne hors ligne. Les deux nouveaux duels sont des adaptations natives de leurs règles principales, avec une interface simplifiée : ils ne reproduisent pas encore tous les détails visuels, les animations, les sons, les scores et les réglages des versions web.

## Tests

Avec Node.js 22 : `npm ci`, puis `npm test`. Les tests de navigateur utilisent `npx playwright install chromium` puis `npm run test:browser`. GitHub Actions exécute ces tests à chaque push et pull request. Ils couvrent une partie des règles, mais ne remplacent pas des tests visuels sur téléphone et navigateur.

## Publication GitHub Pages

Dans les paramètres du dépôt, sélectionner **Pages → Build and deployment → GitHub Actions**. Après fusion vers `main`, le workflow déploie la version web si les tests réussissent. Le déploiement ne se fait pas depuis une branche de travail.

## Application Android

Le projet natif se trouve dans [`quoridor-3d-futuriste-android/`](quoridor-3d-futuriste-android/README.md). Le workflow Android compile l'APK debug et exécute les tests Kotlin sur GitHub Actions.
