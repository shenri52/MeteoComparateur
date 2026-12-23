# Feuille de route — Météo Comparateur

Mise à jour : 23 décembre 2026. Version préparée : 0.16.2 (pas encore publiée).

## Reste à faire

### Application
- [ ] Tester sur le HONOR : mise à jour intégrée, installation depuis la copie privée, sections de pluie, écran À propos et liens des fournisseurs.
- [ ] Vérifier l'interface sur les petits écrans.
- [ ] Tester l'actualisation et le comportement lorsque certains fournisseurs sont indisponibles.
- [ ] Étudier la recommandation automatique du meilleur modèle.

### Fiabilité météo
- [ ] Vérifier que la collecte après fusion restaure et conserve correctement l'historique.
- [ ] Surveiller les erreurs réseau et la croissance de l'historique.
- [ ] Vérifier la purge réelle des prévisions brutes après sept jours.
- [ ] Attendre plusieurs semaines de données, puis valider les premiers scores et les calculs.

### Sécurité et maintenance
- [ ] Supprimer les deux branches devenues inutiles après vérification : `maintenance/fix-reliability-history-source` et `feature/ukmo-global-model`.
- [ ] **En dernier uniquement : effectuer une vérification de sécurité finale, incluant le scan complet de l'historique Git. Ne pas relancer ce contrôle avant que toutes les autres tâches de la feuille de route soient terminées.**

La revue périodique des dépendances et des permissions est automatisée chaque semaine par GitHub Actions. Le dépôt ne contient volontairement pas de licence de réutilisation du code source.

## Publication d'une nouvelle version

La préparation technique, les PR, les contrôles CI, la fusion et la compilation signée de confiance sont effectués avant la publication.

**B — action du propriétaire**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer une Release avec un tag `vX.Y.Z` sur `main`.
3. Titre : `MeteoComparateur vX.Y.Z`.
4. Publier sans téléverser manuellement l'APK. GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — tests sur le HONOR**
1. Installer la mise à jour depuis l'application ou la Release.
2. Vérifier les fonctions modifiées et les écrans principaux.
3. Confirmer que l'application démarre, que les fournisseurs répondent et que le téléchargement temporaire est nettoyé après installation réussie.

Ne publier la Release qu'après confirmation que le build de confiance sur `main` est réussi et que le certificat de l'APK correspond à l'empreinte attendue.
