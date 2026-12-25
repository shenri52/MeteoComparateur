# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Validation de la v0.17.2
- [ ] Installer la Release sur le HONOR et contrôler le résumé, la matrice, les détails horaires, les meilleurs créneaux, la localisation et la mise à jour.

### Changement de nom — priorité suivante
- [ ] Choisir le nouveau nom après vérification des applications, dépôts GitHub, domaines et marques proches ; candidats à comparer : « Meteodiff » et « Météo Plurielle ».
- [ ] Renommer de façon coordonnée le dépôt GitHub, le nom affiché de l'application Android et toutes les références visibles (README, documentation, workflows, descriptions, liens et métadonnées), sans changer l'identifiant Android ni la clé de signature afin de préserver les mises à jour sur l'installation existante.
- [ ] Mettre à jour les titres et, si nécessaire, les noms des APK et autres fichiers joints aux Releases historiques ; conserver les tags de version et les anciennes Releases pour préserver l'historique et les liens autant que possible. Ne supprimer une Release qu'en cas de nécessité clairement justifiée.
- [ ] Vérifier compilation, tests, liens, workflows et publication d'une Release sous le nouveau nom.

## À étudier ultérieurement — ne pas traiter maintenant
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé ; inclure l'étude d'ICON-D2 et éventuellement ECMWF AIFS.
- [ ] Étudier les horaires de marées uniquement si les données sont librement accessibles et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : données journalières pour le mois en cours, récapitulatif mensuel des trois derniers mois pour la ville sélectionnée et recherche par date et ville.

## Terminé
- [x] Release v0.17.2 publiée avec l'APK et le fichier `SHA256SUMS.txt`.
- [x] Retouches d'interface demandées : formulation du signal de pluie, noms des modèles harmonisés avec le détail horaire, goutte et quantité centrées dans la matrice, descriptifs justifiés et boutons À propos réalignés.
- [x] README : clarification du caractère personnel et indépendant du projet, des noms de services cités et de l'absence de licence générale de réutilisation.
- [x] Version Android 0.17.2 (versionCode 35), contrôles CI réussis, build signé sur `main` et scan de sécurité réussis.
- [x] PR #79 fusionnée : résumé (cumul de pluie sur 6 h uniquement si la couverture est complète, écarts entre modèles et indication en gras du nombre de modèles signalant de la pluie), matrice horaire et page À propos ajustés.
- [x] Harmonisation des noms des six modèles dans le tableau et la matrice.
- [x] Meilleurs créneaux : seuil minimal explicite de 2 h, libellé simplifié et critères présentés en liste ; algorithme des périodes continues conservé.
- [x] Relecture des changements ; tests Python/Kotlin, compilation Android et scans de sécurité réussis.
- [x] Release v0.17.1 publiée avec l'APK et le fichier SHA256SUMS.
- [x] Vérification des sources, cache météo, validation des données et mécanisme de mise à jour renforcés.
- [x] Nettoyage des branches effectué après les précédents travaux.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les changements et effectuer la relecture complète du code.
2. Exécuter les tests et vérifier le scan de sécurité.
3. Préparer la version, puis confirmer le build signé sur `main`, la cohérence du tag et l'augmentation de versionCode.
4. Préparer le titre de la Release et vérifier le nom des fichiers que GitHub Actions y joindra.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
3. Après validation, mettre à jour la feuille de route et préparer la version suivante.
