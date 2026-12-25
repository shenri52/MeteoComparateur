# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Préparation et publication de la v0.17.2
- [ ] Terminer les contrôles CI de la PR #80 et fusionner la version Android 0.17.2 (versionCode 35).
- [ ] Vérifier sur main le build signé et le scan de sécurité.
- [ ] Créer la Release GitHub v0.17.2 (à faire par l'utilisateur) et vérifier la présence de l'APK et de SHA256SUMS.txt.
- [ ] Après publication, installer la Release sur le HONOR et contrôler le résumé, la matrice, les détails horaires, les meilleurs créneaux, la localisation et la mise à jour.

### Changement rapide de nom — priorité suivante
- [ ] Choisir entre « Meteodiff », « Météo Plurielle » et une autre proposition après vérification des applications, dépôts GitHub, domaines et marques proches.
- [ ] Renommer de façon coordonnée le dépôt GitHub, le nom affiché de l'application Android et toutes les références visibles (README, documentation, workflows, descriptions, liens et métadonnées), sans changer l'identifiant Android de l'application afin de préserver les mises à jour sur l'installation existante.
- [ ] Vérifier compilation, tests, liens, workflows et publication d'une Release sous le nouveau nom.

## À étudier ultérieurement — ne pas traiter maintenant
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé ; inclure l'étude d'ICON-D2 et éventuellement ECMWF AIFS.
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
1. Terminer les changements et effectuer la relecture complète du code.
2. Exécuter les tests et vérifier le scan de sécurité.
3. Préparer la version, puis confirmer le build signé sur main, la cohérence du tag et l'augmentation de versionCode.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et SHA256SUMS.txt ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
