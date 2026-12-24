# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée sur la branche de travail : 0.16.6 (versionCode 33). La PR et le build de validation restent à effectuer ; aucune Release n'est publiée.

## Reste à faire

### 1. Interface et usage quotidien
- [x] Remplacer l'accès « Fiabilité » par « Meilleurs créneaux » et baser le repérage sur les prévisions horaires existantes (dans la branche de travail).
- [ ] Rendre l'accueil plus immédiatement compréhensible : synthèse courte des prochaines heures, pluie, vent, température et accord/désaccord entre modèles.
- [ ] Vérifier la cohérence générale des écrans après les modifications.

### 2. Modèles météo
- [ ] Étudier ECMWF IFS comme éventuel sixième modèle gratuit et vérifier qu'il apporte une information complémentaire. Ne l'ajouter que si son intérêt est démontré.

### 3. Sécurité et revue finale
- [ ] Effectuer un scan complet de l'historique Git avec Gitleaks ou TruffleHog.
- [ ] Vérifier l'état de GitHub Secret Scanning et traiter les éventuelles alertes.
- [ ] Faire une dernière revue du projet avec une autre IA après les modifications.

### 4. Validation technique
- [ ] Terminer les contrôles de la PR, fusionner sur `main` et confirmer le build signé de confiance avec l'APK en artefact.

Aucun test sur le HONOR avant la fin de ces étapes.

## Étapes de publication — après validation complète

**A — Assistant**
1. Terminer les améliorations et vérifications.
2. Effectuer l'audit de sécurité et la revue finale.
3. Fusionner la PR et confirmer le build signé de confiance sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.6` sur `main`, titre `MeteoComparateur v0.16.6`.
3. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.
3. Confirmer le nettoyage des fichiers temporaires après installation.

Ne pas publier ni installer avant validation complète de l'étape A.
