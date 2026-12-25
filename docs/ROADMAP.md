# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire — MeteoComparateur

### Release v0.17.5 — intégrer les corrections de la PR #93
- [x] PR #93 fusionnée : descriptions fournisseurs sans URL longues dans les paragraphes, liens séparés et cliquables.
- [x] README : préciser que le projet est sans lien avec Verif (WFRT).
- [x] Build signé sur `main` après fusion : tests Python/Kotlin, validation du keystore et compilation réussis.
- [x] Scan complet des secrets sur `main` réussi.
- [x] APK signé et rapport de dépendances générés.
- [x] Release v0.17.4 déjà publiée avant la PR #93 : elle conserve son historique, mais son APK ne contient pas les changements de la PR #93.
- [ ] Préparer la v0.17.5 (versionCode 38) et faire vérifier la PR, ses contrôles CI et le build signé sur `main`.
- [ ] Publier la Release v0.17.5 avec APK et `SHA256SUMS.txt`.
- [ ] Tester sur le HONOR : descriptions des six fournisseurs, alignements des boutons, matrice et affichage général.

### Renommage en MeteoVerif
- [x] Nom retenu : **MeteoVerif**, sous réserve des vérifications officielles d'antériorité.
- [x] Sous-titre retenu : « Comparaison de modèles météo ».
- [x] README : mention explicite de l'absence de lien avec Verif (WFRT), outil distinct.
- [ ] Vérifier « MeteoVerif » et « Meteo Verif » dans les bases officielles INPI et EUIPO/TMview, notamment les classes 9 et 42, puis vérifier les domaines `meteoverif.fr` et `meteoverif.com`.
- [ ] Préparer et publier d'abord une version de transition qui accepte l'ancienne et la nouvelle adresse GitHub pour la recherche des mises à jour.
- [ ] Après publication de cette version, renommer le dépôt GitHub.
- [ ] Mettre ensuite à jour toutes les références à l'ancien nom : nom affiché de l'application, documentation, workflows, liens, noms d'artefacts et d'APK, titres et fichiers des Releases lorsque possible.
- [ ] Préserver l'identifiant Android effectif, la clé de signature, les tags et l'historique des Releases.
- [ ] Vérifier les mises à jour automatiques, liens, workflows, compilation et publication sous le nouveau nom.

## À étudier ultérieurement — ne pas traiter maintenant
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, notamment ICON-D2 et éventuellement ECMWF AIFS.
- [ ] Étudier les marées uniquement si les données sont gratuites et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : mois en cours, récapitulatif des trois derniers mois et recherche par date et ville.

## Terminé
- [x] Release v0.17.4 publiée avec APK et `SHA256SUMS.txt`. Elle reste inchangée ; les corrections de la PR #93 seront distribuées dans la v0.17.5.
- [x] PR #88 : corrections du résumé, de la matrice et des textes explicatifs.
- [x] PR #89 : préparation de la version 0.17.4.
- [x] PR #93 : correction des descriptions et liens de la page « À propos », indépendance vis-à-vis de Verif (WFRT).
- [x] Build signé et scan complet des secrets réussis sur `main` après la PR #93.
- [x] Fonctionnalité de fiabilité statistique supprimée ; aucun retour prévu.
- [x] README clarifié sur le caractère personnel et indépendant du projet et l'absence de licence générale de réutilisation.

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests et contrôles de sécurité ; ne fusionner qu'après réussite.
3. Préparer la version et vérifier le `versionCode`.
4. Vérifier le build signé sur `main` et l'APK généré.
5. Donner le tag et le titre exacts de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le tag et le titre fournis.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier que les deux fichiers sont présents.

**C — Assistant puis utilisateur**
1. Vérifier les fichiers publiés et la somme SHA-256.
2. Demander le test sur le téléphone HONOR seulement lorsque la version publiée est prête.
3. Après le retour du test, corriger si nécessaire et mettre à jour cette feuille de route.
