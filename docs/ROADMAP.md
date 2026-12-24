# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée : 0.16.6 (versionCode 33). PR #46 (remplacement de Fiabilité) et PR #48 (synthèse d'accueil) fusionnées. Build signé de confiance v0.16.6 sur `main` réussi ; artefact APK disponible ; aucune Release n'est publiée.

## Reste à faire

### 1. Interface et usage quotidien
- [x] Remplacer l'accès « Fiabilité » par « Meilleurs créneaux ».
- [x] Ajouter à l'accueil une synthèse des six prochaines heures : pluie signalée, plage de température, vent maximal et écart de température entre modèles.
- [ ] Vérifier la cohérence générale des écrans lors du test final sur le HONOR.

### 2. Modèles météo
Aucun sixième modèle n'est retenu pour le moment :
- ECMWF IFS HRES n'apporterait pas une source indépendante en France : MET Norway utilise déjà ECMWF HRES pour ses prévisions hors régions nordiques.
- JMA GSM global est trop grossier pour notre usage local (environ 55 km et pas de sorties natives horaires).
- GEM Global est moins réactif pour les prochaines heures (environ 15 km, sorties natives toutes les 3 h, mises à jour toutes les 12 h).

On ne réétudiera un ajout que si un modèle réellement complémentaire fournit des données horaires utiles. Références : [MET Norway — sources des prévisions](https://docs.api.met.no/doc/locationforecast/datamodel), [Open-Meteo — ECMWF](https://open-meteo.com/en/docs/ecmwf-api), [JMA](https://open-meteo.com/en/docs/jma-api), [GEM](https://open-meteo.com/en/docs/gem-api).

### 3. Sécurité et revue finale
- [ ] Effectuer un scan complet de l'historique Git avec Gitleaks ou TruffleHog.
- [ ] Vérifier l'état de GitHub Secret Scanning et traiter les éventuelles alertes.
- [ ] Faire une dernière revue du projet avec une autre IA après les modifications.

### 4. Validation finale
- [x] Build signé v0.16.6 sur `main` confirmé ; artefact `MeteoComparateur-APK` disponible dans Actions.
- [ ] Faire une seule installation et validation complète sur le HONOR, après les vérifications de sécurité et la revue finale.

Aucun test sur le HONOR avant la fin de tous les travaux.

## Étapes de publication — après validation complète

**A — Assistant**
1. Terminer l'audit de sécurité et la revue finale.
2. Si ces vérifications entraînent une modification du code, refaire et confirmer le build signé sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.6` sur `main`, titre `MeteoComparateur v0.16.6`.
3. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.

Ne pas publier ni installer avant validation complète de l'étape A.
