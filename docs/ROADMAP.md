# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée : 0.16.6 (versionCode 33). PR #46 (remplacement de Fiabilité) et PR #48 (synthèse d'accueil) fusionnées. Build signé de confiance v0.16.6 sur `main` réussi ; artefact APK disponible ; aucune Release n'est publiée.

## Reste à faire

### 1. Interface et usage quotidien
- [x] Remplacer l'accès « Fiabilité » par « Meilleurs créneaux ».
- [x] Ajouter à l'accueil une synthèse des six prochaines heures : pluie signalée, plage de température, vent maximal et écart de température entre modèles.
- [ ] Vérifier la cohérence générale des écrans lors du test final sur le HONOR.

### 2. Modèles à étudier
Aucun ajout n'est prévu dans la version actuelle. Garder ces pistes pour une étude ultérieure, sans alourdir l'application :
- **ARPEGE** : comparer son apport par rapport à AROME, notamment pour les tendances à plus longue échéance.
- **ICON-D2 2,2 km** : vérifier la couverture réelle des villes suivies et l'intérêt de sa résolution locale.
- **ECMWF AIFS** (éventuellement) : évaluer l'intérêt d'une comparaison entre prévisions par IA et modèles physiques, en tenant compte de sa résolution et de ses échéances natives.

Un modèle ne sera ajouté que s'il apporte une information réellement complémentaire, exploitable et utile dans l'interface existante.

### 3. Sécurité et revue finale
- [x] Scanner l'ensemble de l'historique Git avec Gitleaks : exécution complète sur `main` réussie (24/12/2026).
- [ ] Vérifier l'état de GitHub Secret Scanning et traiter les éventuelles alertes.
- [ ] Faire une dernière revue du projet avec une autre IA après les modifications.

### 4. Validation finale
- [x] Build signé v0.16.6 sur `main` confirmé ; artefact `MeteoComparateur-APK` disponible dans Actions.
- [ ] Faire une seule installation et validation complète sur le HONOR, après les vérifications de sécurité et la revue finale.

Aucun test sur le HONOR avant la fin de tous les travaux.

## Étapes de publication — après validation complète

**A — Assistant**
1. Terminer la vérification GitHub Secret Scanning et la revue finale.
2. Si ces vérifications entraînent une modification du code, refaire et confirmer le build signé sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.6` sur `main`, titre `MeteoComparateur v0.16.6`.
3. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.

Ne pas publier ni installer avant validation complète de l'étape A.
