# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Corrections suite au retour utilisateur
- [ ] Résumé : afficher « Pluie signalée » avant « Pluie prévue ».
- [ ] Matrice : placer sur une même ligne la température, la goutte, puis la quantité en mm.
- [ ] À propos : conserver la justification et vérifier que tous les textes fournisseurs sont entièrement visibles, sans rognage.

### Prochaine version corrective et validation HONOR
- [x] Release GitHub v0.17.3 publiée avec le tag `v0.17.3` ; APK et `SHA256SUMS.txt` présents et vérifiés.
- [ ] Recevoir et traiter tous les retours, puis préparer et publier la prochaine version corrective.
- [ ] Tester cette nouvelle version sur le HONOR : résumé, matrice 24 h, détails horaires, meilleurs créneaux, localisation et mise à jour.

### Trouver un nouveau nom — priorité suivante
- [ ] Continuer la recherche d'un nom réellement distinctif, de préférence inventé. Première évaluation : « MaMeteo » est trop générique et déjà employé dans l'univers météo ; « Meteodiff » est abandonné ; « Met'Infos » reste à écarter provisoirement, car il est descriptif et proche de « METinfos » ; « Mltitemps » est à examiner avec prudence, car il évoque fortement « MultiTemps », déjà utilisé pour un service de feuilles de temps et un outil/nom de jeu ; « AvisTemps » n'a pas fait ressortir d'occurrence exacte notable dans les premières recherches, mais reste assez descriptif et sa disponibilité n'est pas établie. Ces deux dernières pistes ne sont donc ni validées ni déclarées disponibles. Vérifier les applications, dépôts GitHub, domaines (.fr/.com) et antériorités de marques pour tout candidat ; aucune disponibilité juridique ne sera présumée sans recherche de similitudes.
- [ ] Après validation du nom, renommer de façon coordonnée le dépôt GitHub, le nom affiché de l'application Android et toutes les références visibles (README, documentation, workflows, descriptions, liens et métadonnées), sans changer l'identifiant Android ni la clé de signature.
- [ ] Mettre à jour les titres et, si nécessaire, les noms des APK et autres fichiers joints aux Releases historiques ; conserver les tags et l'historique autant que possible.
- [ ] Vérifier compilation, tests, liens, workflows et publication d'une Release sous le nouveau nom.

## À étudier ultérieurement — ne pas traiter maintenant
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé ; inclure l'étude d'ICON-D2 et éventuellement ECMWF AIFS.
- [ ] Étudier les horaires de marées uniquement si les données sont librement accessibles et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : données journalières pour le mois en cours, récapitulatif mensuel des trois derniers mois pour la ville sélectionnée et recherche par date et ville.

## Terminé
- [x] Release v0.17.3 publiée avec l'APK et le fichier `SHA256SUMS.txt` ; fichiers vérifiés.
- [x] Release v0.17.2 publiée avec l'APK et le fichier `SHA256SUMS.txt`.
- [x] PR #84 fusionnée : version Android 0.17.3 (versionCode 36) préparée ; tests Python/Kotlin, compilation Android, audit des dépendances/permissions et scan de secrets réussis.
- [x] Build signé de la branche `main` pour la v0.17.3 réussi ; APK `MeteoComparateur-APK` généré et vérifié dans GitHub Actions (25 décembre 2026).
- [x] PR #83 fusionnée : formulation du signal de pluie au singulier/pluriel, noms harmonisés, goutte et quantité centrées, textes explicatifs justifiés et boutons À propos réalignés.
- [x] README : clarification du caractère personnel et indépendant du projet, des noms de services cités et de l'absence de licence générale de réutilisation.
- [x] PR #79 : résumé des six prochaines heures, matrice horaire et page À propos ajustés.
- [x] Meilleurs créneaux : seuil minimal explicite de 2 h, critères en liste et algorithme des périodes continues conservé.
- [x] Version Android 0.17.2 (versionCode 35), contrôles CI et build signé sur `main`.
- [x] Vérification des sources, cache météo, validation des données et mécanisme de mise à jour renforcés.
- [x] Nettoyage des branches effectué après les précédents travaux.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les changements et effectuer la relecture complète du code.
2. Exécuter les tests et vérifier le scan de sécurité.
3. Préparer la version, vérifier l'augmentation du versionCode et confirmer le build signé sur `main`.
4. Préparer le titre de la Release et vérifier les noms des fichiers joints par GitHub Actions.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
3. Après validation, mettre à jour la feuille de route et préparer la version suivante.
