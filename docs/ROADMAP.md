# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### Publication v0.17.1 — à faire par l'utilisateur
- [ ] Créer la Release GitHub avec le tag `v0.17.1` et le titre `MeteoComparateur v0.17.1`.
- [ ] Vérifier que GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

### Validation finale sur le HONOR
- [ ] Installer la Release et vérifier la localisation « Ma position », l'accueil, la matrice sur 24 h, les points de pluie Infoclimat (cumul GFS de 3 h), les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.

## Terminé

- [x] Version Android préparée : `versionName 0.17.1`, `versionCode 34`.
- [x] PR #77 fusionnée dans `main`.
- [x] Tests et compilation Android réussis sur `main` ; artefact APK officiel disponible.
- [x] Scan complet de l'historique Git avec Gitleaks réussi.
- [x] Relecture complète du code par l'assistant pour les changements intégrés.
- [x] ARPEGE Europe intégré comme sixième modèle et disponibilité de son flux horaire vérifiée.
- [x] Matrice horaire intégrée : couleur pour la température et point bleu pour la pluie ; le cas particulier du cumul Infoclimat sur 3 h est expliqué.
- [x] Corrections de navigation, des cartes horaires et de la localisation « Ma position » intégrées ; le fonctionnement réel de la localisation reste à confirmer sur le HONOR.
- [x] Décalage horaire Infoclimat corrigé : les horodatages JSON sans fuseau sont interprétés en UTC et l'ancien cache est écarté.
- [x] Cache météo, validation des données, User-Agent MET Norway et vérification des mises à jour renforcés.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les développements et corrections.
2. Exécuter les tests et effectuer la relecture complète du code.
3. Vérifier le scan de sécurité.
4. Confirmer le build signé sur `main`, la correspondance entre `versionName` et le tag, et l'augmentation de `versionCode`.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Utilisateur — validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
