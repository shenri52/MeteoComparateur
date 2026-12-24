# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### 1. Matrice horaire
- [ ] Terminer la vérification de la PR #68 : compilation Android, tests et scan de sécurité.
- [ ] Vérifier la lisibilité sur petit écran et le défilement horizontal sur 24 h.
- [ ] Vérifier les points de pluie : un point par heure pour les modèles horaires ; pour Infoclimat, trois points sur les trois heures couvertes par son cumul GFS de 3 h. La légende doit préciser qu'il s'agit d'un seul cumul sur trois heures, pas de trois valeurs horaires.

### 2. Modèles météo à étudier
- [ ] ARPEGE : intérêt complémentaire par rapport à AROME.
- [ ] ICON-D2 2,2 km : couverture des villes suivies et intérêt de sa résolution.
- [ ] Éventuellement ECMWF AIFS.
- [ ] N'intégrer un modèle que s'il apporte une information utile à « En bref », « Meilleurs créneaux » et à la matrice.

### 3. Validation finale sur le HONOR
- [ ] Après les développements et la Release finale, vérifier la localisation « Ma position », l'accueil, la matrice, les détails horaires, les meilleurs créneaux et le parcours de mise à jour.

## Vérifications déjà terminées

- [x] Corrections des boutons de navigation et de sélection, des cartes horaires et des intitulés fournisseurs (PR #67).
- [x] Bouton « Ma position » renforcé avec plusieurs fournisseurs Android et une position récente en secours ; vérification réelle sur le HONOR encore à faire.
- [x] Convention Infoclimat confirmée : les clés JSON sans fuseau sont en UTC ; les cumuls pluie de 3 h sont horodatés à la fin de leur intervalle.
- [x] Correction Infoclimat UTC fusionnée dans main (PR #65), ancien cache écarté et tests unitaires hiver/été ajoutés.
- [x] User-Agent MET Norway utilisant la version réellement installée (PR #63).
- [x] Secrets de signature limités à l'étape de build, APK debug séparé de l'APK release et tests Kotlin ajoutés à la CI (PR #56).
- [x] Cache Infoclimat robuste, valeurs non finies filtrées, résumé pluie sur 6 h corrigé, anciennes prévisions écartées après changement de ville et vérification de signature APK adaptée à Android récent (PR #57).
- [x] Copie et vérification des APK téléchargés déplacées hors du fil principal (PR #58).
- [x] Validation des valeurs Infoclimat dès leur réception (PR #62).
- [x] Scan complet de l'historique Git avec Gitleaks réussi sur main.
- [x] GitHub Secret Scanning : aucune alerte, confirmé par l'utilisateur.
- [x] Relecture complète du code par l'assistant ; aucun autre avis IA sollicité.
- [x] Build Android signé sur main et artefact APK vérifiés après les dernières corrections fusionnées.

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
