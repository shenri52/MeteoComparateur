# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### 1. Modèles météo
- [ ] Évaluer ARPEGE Europe intégré : disponibilité réelle des données et apport par rapport à AROME dans « En bref », « Meilleurs créneaux » et la matrice.
- [ ] Étudier ICON-D2 2,1 km : couverture limitée à l'Europe centrale et seulement une partie de la France ; vérifier les communes concernées avant toute intégration.

ECMWF AIFS est écarté pour l'instant : ses échéances natives sont espacées de 6 heures, ce qui ne convient pas à la comparaison horaire sur 24 heures.

### 2. Validation finale sur le HONOR
- [ ] Après les développements et la Release finale, vérifier la localisation « Ma position », l'accueil, la matrice (lisibilité et défilement horizontal sur 24 h), les points de pluie dont le cumul Infoclimat sur 3 h, les détails horaires, les meilleurs créneaux et le parcours de mise à jour.

## Vérifications déjà terminées

- [x] PR #68 fusionnée : matrice horaire en place ; couleur pour la température et point bleu pour la pluie.
- [x] ARPEGE Europe ajouté comme sixième modèle pour évaluation (résolution ~11 km, échéances horaires, actualisation toutes les 6 h).
- [x] Build Android signé et scan de sécurité réussis sur main après l'intégration d'ARPEGE (PR #70) ; artefact APK disponible.
- [x] Cas Infoclimat expliqué : trois points couvrent les trois heures d'un seul cumul GFS de 3 h, et ne représentent pas trois cumuls horaires.
- [x] Compilation Android, tests et build signé réussis sur main après la PR #68 ; artefact APK disponible.
- [x] Scan complet de sécurité réussi sur main après la PR #68.
- [x] Corrections des boutons de navigation et de sélection, des cartes horaires et des intitulés fournisseurs (PR #67).
- [x] Bouton « Ma position » renforcé avec plusieurs fournisseurs Android et une position récente en secours ; vérification réelle sur le HONOR encore à faire.
- [x] Convention Infoclimat confirmée : les clés JSON sans fuseau sont en UTC ; les cumuls pluie de 3 h sont horodatés à la fin de leur intervalle.
- [x] Correction Infoclimat UTC fusionnée dans main (PR #65), ancien cache écarté et tests unitaires hiver/été ajoutés.
- [x] User-Agent MET Norway utilisant la version réellement installée (PR #63).
- [x] Sécurité de la signature APK, cache météo, validation des données et vérification de mise à jour renforcés (PR #56, #57, #58, #62).
- [x] Scan complet de l'historique Git avec Gitleaks réussi ; aucune alerte GitHub Secret Scanning, confirmé par l'utilisateur.
- [x] Relecture complète du code par l'assistant ; aucun autre avis IA sollicité.

## Étapes de publication — à chaque nouvelle Release

**A — Assistant**
1. Terminer les développements et corrections.
2. Exécuter les tests et effectuer la relecture complète du code.
3. Vérifier le scan de sécurité.
4. Confirmer le build signé sur main et la disponibilité de l'APK.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Utilisateur — validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
