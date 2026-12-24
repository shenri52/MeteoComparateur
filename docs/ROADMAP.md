# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée : 0.16.6 (versionCode 33). La Release 0.16.6 n'est pas encore publiée.

## Reste à faire

### 1. Vérifier les données météo
- [ ] Valider avec des données réelles le cumul GFS/Infoclimat sur 24 h et les blocs de pluie de 3 h.
- [ ] Confirmer le fuseau horaire des dates Infoclimat selon le format réellement renvoyé par l'API.

### 2. Finaliser la mise à jour Android
- [ ] Déplacer la copie et la vérification des APK téléchargés hors du fil principal.
- [ ] Vérifier le parcours complet de téléchargement et d'installation sur une version Android récente.

### 3. Revue finale et validation
- [ ] Faire une dernière relecture indépendante après les corrections.
- [ ] Faire une seule installation et validation complète sur le HONOR : accueil, meilleurs créneaux, détail horaire et mise à jour.

Aucun test sur le HONOR et aucune publication avant la fin des vérifications de l'étape A.

## Modèles à étudier

À conserver comme pistes futures, sans ajout dans la version actuelle :
- **ARPEGE** : comparer son apport par rapport à AROME, notamment pour les tendances à plus longue échéance.
- **ICON-D2 2,2 km** : vérifier la couverture réelle des villes suivies et l'intérêt de sa résolution locale.
- **ECMWF AIFS** (éventuellement) : évaluer l'intérêt d'une comparaison entre prévisions par IA et modèles physiques, compte tenu de sa résolution et de ses échéances natives.

Un modèle ne sera ajouté que s'il apporte une information réellement complémentaire, exploitable et utile dans l'interface existante.

## Vérifications et corrections terminées

- [x] Scan de l'ensemble de l'historique Git avec Gitleaks réussi sur main.
- [x] GitHub Secret Scanning : aucune alerte, confirmé par l'utilisateur.
- [x] PR #56 fusionnée : secrets de signature limités à l'étape de build, APK debug séparé de l'APK release, tests Kotlin ajoutés à la CI.
- [x] Correction du cache Infoclimat : cache malformé rejeté, valeurs non finies ou invalides ignorées.
- [x] Correction du résumé pluie sur 6 h : seules les fenêtres de précipitations complètes comprises dans la période sont comptées.
- [x] Protection contre l'affichage des prévisions d'une ancienne ville après un changement pendant l'actualisation.
- [x] Vérification de signature APK adaptée aux API Android récentes, avec compatibilité pour les anciennes versions.
- [ ] Refaire et confirmer le build signé sur main après ces dernières corrections.

## Étapes de publication — à chaque nouvelle Release

**A — Assistant**
1. Terminer les corrections, tests, vérifications de sécurité et revue finale.
2. Confirmer le build signé sur main et la disponibilité de l'APK.

**B — Utilisateur**
1. Créer la Release sur GitHub avec le tag et le titre correspondant à la version préparée.
2. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute l'APK et SHA256SUMS.txt.

**C — Utilisateur — une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.

Pour la version actuellement préparée : Release v0.16.6, titre MeteoComparateur v0.16.6.
Ne pas publier ni installer avant validation complète de l'étape A.
