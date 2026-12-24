# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026. Version préparée : 0.16.6 (versionCode 33). La Release 0.16.6 n'est pas encore publiée.

## Reste à faire

### 1. Finaliser la correction Infoclimat
- [ ] Vérifier les tests Kotlin et la compilation Android sur la PR.
- [ ] Fusionner la correction après validation, puis confirmer le build signé et le scan de sécurité sur main.

### 2. Validation finale sur le HONOR
- [ ] Après validation de l'étape 1 et publication, tester l'accueil, les meilleurs créneaux, le détail horaire et le parcours complet de mise à jour.

Aucune publication ni installation sur le HONOR avant la fin des vérifications de l'étape A.

## Modèles à étudier

À conserver comme pistes futures, sans ajout dans la version actuelle :
- **ARPEGE** : comparer son apport par rapport à AROME, notamment pour les tendances à plus longue échéance.
- **ICON-D2 2,2 km** : vérifier la couverture réelle des villes suivies et l'intérêt de sa résolution locale.
- **ECMWF AIFS** (éventuellement) : évaluer l'intérêt d'une comparaison entre prévisions par IA et modèles physiques, compte tenu de sa résolution et de ses échéances natives.

Un modèle ne sera ajouté que s'il apporte une information réellement complémentaire, exploitable et utile dans l'interface existante.

## Vérifications déjà terminées

- [x] Convention Infoclimat confirmée : les clés JSON sans fuseau sont en UTC ; chaque cumul pluie de 3 h est horodaté à la fin de son intervalle.
- [x] Le code a été corrigé pour interpréter les dates Infoclimat en UTC, indépendamment du fuseau de la ville.
- [x] Les anciennes entrées de cache utilisant les instants mal interprétés sont écartées grâce à une nouvelle clé de cache UTC.
- [x] Tests unitaires ajoutés pour les dates UTC en hiver et en été.
- [x] Relecture finale complète du code par l'assistant ; aucun autre avis IA sollicité.
- [x] PR #63 fusionnée : le User-Agent MET Norway utilise désormais la version réellement installée.
- [x] CI de la PR #63 : tests Python/Kotlin et compilation Android réussis.
- [x] Build signé sur main après la PR #63 : tests réussis et APK de confiance disponible.
- [x] Scan complet de l'historique Git avec Gitleaks réussi sur main.
- [x] GitHub Secret Scanning : aucune alerte, confirmé par l'utilisateur.
- [x] PR #56 : secrets de signature limités à l'étape de build, APK debug séparé de l'APK release, tests Kotlin ajoutés à la CI.
- [x] PR #57 : cache Infoclimat robuste, valeurs non finies filtrées, résumé pluie sur 6 h corrigé, anciennes prévisions écartées après changement de ville, vérification de signature APK adaptée à Android récent.
- [x] PR #58 : copie et vérification des APK téléchargés déplacées hors du fil principal.
- [x] PR #62 : validation des valeurs Infoclimat dès leur réception.

## Étapes de publication — à chaque nouvelle Release

**A — Assistant**
1. Terminer les corrections, tests, vérifications de sécurité et relecture finale.
2. Confirmer le build signé sur main et la disponibilité de l'APK.

**B — Utilisateur**
1. Créer la Release sur GitHub avec le tag et le titre correspondant à la version préparée.
2. Ne pas téléverser manuellement l'APK : GitHub Actions ajoute l'APK et SHA256SUMS.txt.

**C — Utilisateur — une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.

Pour la version actuellement préparée : Release v0.16.6, titre MeteoComparateur v0.16.6.
Ne pas publier ni installer avant validation complète de l'étape A.
