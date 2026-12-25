# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Préparation et publication de la v0.17.2
- [ ] Vérifier les contrôles CI sur la branche de préparation, puis fusionner la version Android 0.17.2 (versionCode 35).
- [ ] Vérifier sur main le build signé et le scan de sécurité.
- [ ] Créer la Release GitHub v0.17.2 (à faire par l'utilisateur) et vérifier la présence de l'APK et de SHA256SUMS.txt.
- [ ] Après publication seulement, installer la Release sur le HONOR et contrôler le résumé, la matrice, les détails horaires, les meilleurs créneaux, la localisation et la mise à jour.

## À étudier ultérieurement — ne pas traiter pour le moment
- [ ] Choisir un nom distinctif pour l'application, puis renommer l'application Android et le dépôt GitHub ensemble. Pistes à examiner : « Météo Plurielle » et « Météo Croisée ». « Météo Balance » reste possible mais évoque aussi des stations météo de la marque Balance Meteo.
- [ ] Étudier ICON-D2 et éventuellement ECMWF AIFS, sans élargir le résumé tant que leur intérêt n'est pas confirmé.
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé.
- [ ] Étudier les horaires de marées uniquement si les données sont librement accessibles et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : données journalières pour le mois en cours, récapitulatif mensuel des trois derniers mois pour la ville sélectionnée et recherche par date et ville.

## Terminé
- [x] PR #79 fusionnée : résumé (cumul de pluie sur 6 h uniquement si la couverture est complète, écarts entre modèles et indication en gras du nombre de modèles signalant de la pluie), matrice horaire et page À propos ajustés.
- [x] Harmonisation des noms des six modèles dans le tableau et la matrice.
- [x] Meilleurs créneaux : seuil minimal explicite de 2 h, libellé simplifié et critères présentés en liste ; algorithme des périodes continues conservé.
- [x] Relecture des changements de la PR #79 ; tests Python/Kotlin, compilation Android et scan Gitleaks réussis sur la branche.
- [x] Release v0.17.1 publiée avec l'APK et le fichier SHA256SUMS.
- [x] Vérification des sources, cache météo, validation des données et mécanisme de mise à jour renforcés.
- [x] Nettoyage des branches effectué après les précédents travaux.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les changements, relire le code et exécuter les tests.
2. Vérifier le scan de sécurité.
3. Préparer la version, puis confirmer le build signé sur main, la cohérence du tag et l'augmentation de versionCode.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et SHA256SUMS.txt ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
