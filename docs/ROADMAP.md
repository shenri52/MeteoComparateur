# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée : 0.16.6 (versionCode 33). PR #46 fusionnée ; build signé de confiance sur `main` réussi et artefact APK disponible. Aucune Release n'est encore publiée.

## Reste à faire

### 1. Interface et usage quotidien
- [x] Remplacer l'accès « Fiabilité » par « Meilleurs créneaux » ; l'écran utilise les quatre modèles horaires et affiche ses critères.
- [ ] Rendre l'accueil plus immédiatement compréhensible : synthèse courte des prochaines heures, pluie, vent, température et accord/désaccord entre modèles.
- [ ] Vérifier la cohérence générale des écrans lors du test final sur le HONOR.

### 2. Modèles météo
- [ ] Étudier ECMWF IFS comme éventuel sixième modèle gratuit et vérifier qu'il apporte une information complémentaire. Ne l'ajouter que si son intérêt est démontré.

### 3. Sécurité et revue finale
- [ ] Effectuer un scan complet de l'historique Git avec Gitleaks ou TruffleHog.
- [ ] Vérifier l'état de GitHub Secret Scanning et traiter les éventuelles alertes.
- [ ] Faire une dernière revue du projet avec une autre IA après les modifications.

### 4. Nettoyage GitHub
- [x] Supprimer les trois fichiers d'archives de la branche `reliability-data` ; aucun workflow ne l'alimente désormais.
- [ ] Supprimer le pointeur de branche historique `reliability-data` dans GitHub (la branche est maintenant vide et inactive).

### 5. Validation finale
- [x] Build signé de confiance sur `main` : réussi ; artefact `MeteoComparateur-APK` disponible dans Actions.
- [ ] Après les dernières améliorations, refaire le build signé final et confirmer l'artefact.
- [ ] Faire une seule installation et validation complète sur le HONOR, à la toute fin.

Aucun test sur le HONOR avant la fin de tous les travaux.

## Étapes de publication — après validation complète

**A — Assistant**
1. Terminer l'amélioration de l'accueil et l'étude d'IFS.
2. Effectuer l'audit de sécurité et la revue finale.
3. Fusionner les dernières modifications et confirmer le build signé final sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.6` sur `main`, titre `MeteoComparateur v0.16.6`.
3. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.

Ne pas publier ni installer avant validation complète de l'étape A.
