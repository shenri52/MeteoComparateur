# Feuille de route — Météo Comparateur

Mise à jour : 23 décembre 2026. Version préparée : 0.16.2 (pas encore publiée).

## Reste à faire

### Application
- [ ] Valider la compilation et les tests de la PR 0.16.2.
- [ ] Tester sur le HONOR : installation/mise à jour, sections de pluie, À propos et liens.
- [ ] Vérifier l'interface sur les petits écrans.
- [ ] Tester l'actualisation et les fournisseurs indisponibles.
- [ ] Étudier la recommandation automatique du meilleur modèle.

### Fiabilité météo
- [ ] Valider la correction qui restaure les données depuis `reliability-data` avant chaque collecte.
- [ ] Surveiller les collectes et les erreurs réseau.
- [ ] Vérifier la purge réelle après sept jours.
- [ ] Surveiller la croissance de l'historique Git.
- [ ] Attendre les premiers scores et valider les calculs.

### Sécurité et maintenance
- [ ] Confirmer le scan des secrets sur l'ensemble de l'historique Git.
- [ ] Choisir et, si souhaité, ajouter une licence au code source.
- [ ] Continuer la revue des dépendances et des actions GitHub.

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
