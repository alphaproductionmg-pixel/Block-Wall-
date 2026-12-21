# Block Wall — version web de test

La version web reprend intégralement le fichier HTML fourni. Ouvrir `index.html` dans un navigateur ou servir ce dossier avec un serveur HTTP. Le jeu charge Tailwind et les polices depuis des services externes : une connexion est nécessaire pour obtenir l'apparence prévue.

Le fichier fourni propose deux modes : solo contre l'ordinateur et deux joueurs sur le même appareil. Il permet de choisir des murs illimités ou dix murs, la difficulté de l'IA et les émoticônes des joueurs. Cette version web ne comporte pas de mode quatre joueurs. L'application Android est un projet distinct et n'est pas modifiée par ce remplacement.

## Tests

Avec Node.js 22 : `npm ci`, puis `npm test`. Les tests de navigateur utilisent `npx playwright install chromium` puis `npm run test:browser`. GitHub Actions exécute ces tests à chaque push et pull request. Ils couvrent une partie des règles, mais ne remplacent pas des tests visuels sur téléphone et navigateur.

## Publication GitHub Pages

Dans les paramètres du dépôt, sélectionner **Pages → Build and deployment → GitHub Actions**. Après fusion vers `main`, le workflow déploie la version web si les tests réussissent. Le déploiement ne se fait pas depuis une branche de travail.

## Application Android

Le projet natif se trouve dans [`quoridor-3d-futuriste-android/`](quoridor-3d-futuriste-android/README.md). Le workflow Android compile l'APK debug et exécute les tests Kotlin sur GitHub Actions.
