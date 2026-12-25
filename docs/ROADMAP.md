# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Release v0.17.4 — correctifs d'affichage
- [x] Corriger l'ordre du résumé : « Pluie signalée » avant « Pluie prévue ».
- [x] Corriger la matrice : température, goutte, puis quantité en mm.
- [x] Renforcer la justification et les retours à la ligne des descriptions des six fournisseurs.
- [x] PR #88 fusionnée ; tests Python, compilation Android et scan des secrets réussis sur la PR et sur `main`.
- [x] PR #89 fusionnée : version 0.17.4 préparée (versionCode 37).
- [x] Scan des secrets sur `main` après fusion réussi.
- [ ] Confirmer la réussite du build signé sur `main` et vérifier l'APK généré.
- [ ] Publier la Release v0.17.4 ; vérifier l'APK et `SHA256SUMS.txt`.
- [ ] Vérifier sur le HONOR que les descriptions ne sont plus rognées et que la matrice est lisible.

### Nouveau nom du projet
- [ ] Approfondir « AvisTemps ». Les recherches exactes sur le Web, GitHub et les boutiques d'applications n'ont pas fait ressortir d'utilisation notable de ce nom exact dans la météo. En revanche, « Avitime » est un service actif en `.fr`, consacré aux avis de consommateurs sur des produits ; ce n'est pas une application météo, mais la proximité visuelle et sonore avec « AvisTemps » mérite prudence. Source consultée : https://avitime.fr/faq. Aucun résultat officiel n'a encore confirmé la disponibilité de `avistemps.fr` ou `avistemps.com`, ni l'absence d'antériorité de marque. La recherche AFNIC et la recherche de marques INPI restent à effectuer directement dans leurs outils officiels. « AvisTemps » reste donc une piste, pas un nom validé.
- [ ] Décider du nouveau nom, puis renommer ensemble le dépôt GitHub, le nom affiché de l'application et toutes les références visibles, sans changer l'identifiant Android effectif ni la clé de signature.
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
- [x] PR #88 fusionnée : corrections du résumé, de la matrice et de l'affichage des descriptions fournisseurs.
- [x] Build signé sur `main` après PR #88 réussi ; APK de compilation généré et artifact GitHub Actions disponible.
- [x] Scan complet des secrets sur `main` après PR #88 réussi.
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
