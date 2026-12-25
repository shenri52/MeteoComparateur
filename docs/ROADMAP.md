# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Release v0.17.4
- [x] Correctifs du résumé, de la matrice et des descriptions fournisseurs intégrés (PR #88).
- [x] Version 0.17.4 préparée et PR #89 fusionnée (versionCode 37).
- [x] Build signé sur `main` réussi ; APK et rapport de dépendances générés.
- [x] Scan des secrets sur `main` réussi.
- [ ] Publier la Release v0.17.4 et vérifier l'APK ainsi que `SHA256SUMS.txt`.
- [ ] Vérifier sur le HONOR que les descriptions ne sont plus rognées et que la matrice est lisible.

### Nouveau nom du projet
- [x] Écarter « AvisTemps » : proximité avec « Avitime », service existant d'avis consommateurs, trop gênante pour le nom recherché.
- [x] Retenir « Cielivio » comme nouvelle proposition à examiner. C'est un nom inventé, court et prononçable ; « Ciel » donne une évocation météo sans reprendre le nom d'un fournisseur. Les recherches exactes préliminaires sur le Web et GitHub n'ont pas fait ressortir d'application, de dépôt ou de marque notable sous ce nom. Cela ne prouve ni la disponibilité des domaines ni l'absence d'antériorité.
- [ ] Vérifier officiellement « Cielivio » dans les bases de marques INPI et la disponibilité des domaines `.fr` et `.com` via l'AFNIC / les registres concernés.
- [ ] Après validation du nom, renommer ensemble le dépôt GitHub, le nom affiché de l'application et toutes les références visibles, sans changer l'identifiant Android effectif ni la clé de signature.
- [ ] Mettre à jour les titres et, si nécessaire, les noms des fichiers des anciennes Releases, tout en conservant tags et historique.
- [ ] Vérifier les liens, workflows, compilation et publication sous le nouveau nom.

### Validation utilisateur
- [ ] Après publication de la v0.17.4, tester sur le HONOR : résumé, matrice 24 h, descriptions fournisseurs, détails horaires, meilleurs créneaux, localisation et mise à jour.

## À étudier ultérieurement — ne pas traiter maintenant
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé ; inclure ICON-D2 et éventuellement ECMWF AIFS.
- [ ] Étudier les horaires de marées uniquement si les données sont librement accessibles et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : données journalières du mois en cours, récapitulatif mensuel des trois derniers mois et recherche par date et ville.

## Terminé
- [x] Release v0.17.3 publiée avec APK et `SHA256SUMS.txt` vérifiés.
- [x] PR #88 fusionnée ; corrections d'affichage revues et tests Python, compilation Android et scan des secrets réussis.
- [x] PR #89 fusionnée ; version 0.17.4 préparée.
- [x] Build signé sur `main` après PR #89 réussi ; artifact APK disponible.
- [x] Scan complet des secrets sur `main` après PR #89 réussi.
- [x] README clarifié sur le caractère personnel et indépendant du projet et l'absence de licence générale de réutilisation.
- [x] Meilleurs créneaux : périodes continues d'au moins 2 h, critères explicités et algorithme conservé.
- [x] Fonctionnalité de fiabilité statistique supprimée ; branches précédentes nettoyées.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests et contrôles de sécurité.
3. Préparer la version et vérifier le versionCode.
4. Confirmer le build signé sur `main` et vérifier l'APK généré.
5. Préparer le titre et le tag de la Release.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre fournis.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier les écrans et fonctions concernés, notamment ceux modifiés.
3. Signaler les anomalies ; après validation, mettre à jour la feuille de route.
