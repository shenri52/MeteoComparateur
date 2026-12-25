# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire — MeteoComparateur

### Release v0.17.5
- [x] Corrections de la page « À propos » intégrées (PR #93) : descriptions sans URL longues et liens séparés et cliquables.
- [x] README : préciser que le projet est indépendant et sans lien avec Verif (WFRT).
- [x] Préparation de la v0.17.5 (versionCode 38) revue et fusionnée (PR #94).
- [x] Contrôles de la PR réussis : build Android, audit dépendances/permissions et scan des secrets.
- [x] Sur `main` : build signé réussi, tests Python/Kotlin et validation du keystore réussis ; scan complet des secrets réussi.
- [x] APK signé et rapport de dépendances générés.
- [ ] Publier la Release **v0.17.5** avec l'APK et `SHA256SUMS.txt`.
- [ ] Après publication, tester sur le téléphone HONOR : textes des six fournisseurs, liens, alignement des boutons, matrice et affichage général.

### Renommage en MeteoVerif
- [x] Nom retenu : **MeteoVerif** ; sous-titre : « Comparaison de modèles météo ».
- [x] README : mention explicite de l'absence de lien avec Verif (WFRT), outil distinct.
- [ ] Vérifier « MeteoVerif » et « Meteo Verif » dans les bases officielles INPI et EUIPO/TMview (classes 9 et 42), puis vérifier les domaines `meteoverif.fr` et `meteoverif.com`.
- [ ] Préparer et publier d'abord une version de transition acceptant l'ancienne et la nouvelle adresse GitHub pour la recherche des mises à jour.
- [ ] Après publication de cette version, renommer le dépôt GitHub.
- [ ] Mettre à jour toutes les références à l'ancien nom : nom affiché de l'application, documentation, workflows, liens, noms d'artefacts et d'APK, titres et fichiers des Releases lorsque possible.
- [ ] Préserver l'identifiant Android effectif, la clé de signature, les tags et l'historique des Releases.
- [ ] Vérifier les mises à jour automatiques, les liens, les workflows, la compilation et la publication sous le nouveau nom.

## À étudier ultérieurement — ne pas traiter maintenant
- Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, notamment ICON-D2 et éventuellement ECMWF AIFS.
- Étudier les marées uniquement si les données sont gratuites et peuvent être reliées à la ville sélectionnée.
- Étudier un historique météo : mois en cours, récapitulatif des trois derniers mois et recherche par date et ville.

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests et contrôles de sécurité ; ne fusionner qu'après réussite.
3. Préparer la version et vérifier le `versionCode`.
4. Vérifier le build signé sur `main` et l'APK généré.
5. Fournir le tag et le titre exacts de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le tag et le titre fournis.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier que les deux fichiers sont présents.

**C — Assistant puis utilisateur**
1. Vérifier les fichiers publiés et la somme SHA-256.
2. Faire le test sur le téléphone HONOR uniquement lorsque la version publiée est prête.
3. Après le retour du test, corriger si nécessaire et mettre à jour cette feuille de route.
