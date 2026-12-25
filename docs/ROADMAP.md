# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Correctifs demandés — préparation de la v0.17.4
- [x] Code corrigé : « Pluie signalée » apparaît avant « Pluie prévue » dans le résumé.
- [x] Code corrigé : dans la matrice, l'ordre vertical est température, goutte, puis quantité en mm ; la goutte et la quantité sont centrées.
- [x] Code corrigé : justification et retour à la ligne renforcés pour les descriptions des six fournisseurs.
- [ ] Vérification visuelle sur téléphone : confirmer que les six descriptions restent entièrement visibles et que la matrice est lisible, sans texte rogné.

### Validation utilisateur
- [x] Release GitHub v0.17.3 publiée avec le tag `v0.17.3` ; APK et `SHA256SUMS.txt` présents et vérifiés.
- [ ] Après publication de la prochaine version, tester sur le HONOR : résumé, matrice 24 h, descriptions fournisseurs, détails horaires, meilleurs créneaux, localisation et mise à jour.

### Trouver un nouveau nom — priorité suivante
- [ ] Approfondir « AvisTemps » : les recherches web élargies n'ont pas fait ressortir d'application météo, de dépôt GitHub ou d'utilisation notable sous ce nom exact. Cela ne confirme ni la disponibilité des domaines `.fr`/`.com`, ni l'absence d'antériorité de marque ; les vérifications officielles AFNIC/RDAP et INPI restent à effectuer. Le nom reste une piste, non une validation. Pour les autres candidats : « MaMeteo » est trop générique ; « Meteodiff » est abandonné ; « Met'Infos » est écarté provisoirement (descriptif et proche de « METinfos ») ; « Mltitemps » reste à examiner avec prudence (proximité avec « MultiTemps »).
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
