# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

La Release de transition v0.18.0 (versionCode 39) est publiée. Le workflow de publication a réussi et GitHub a joint l'APK signé ainsi que `SHA256SUMS.txt`.

## Reste à faire — MeteoComparateur

### Vérification de la transition v0.18.0
- [x] Installer v0.18.0 par-dessus l'application existante sur le téléphone HONOR : installation confirmée le 25 décembre 2026.
- [x] Confirmer le passage de l'application en version 0.18.0 sur le téléphone.
- [ ] Terminer la vérification du contenu de `SHA256SUMS.txt` et valider le mécanisme de mise à jour après renommage, avant de considérer la transition entièrement terminée.

**Release publiée :**
- Titre : `MeteoComparateur v0.18.0`
- Tag : `v0.18.0`

### Renommage en MeteoVerif
- [ ] Vérifier « MeteoVerif » et « Meteo Verif » dans les bases officielles INPI et EUIPO/TMview (classes 9 et 42), ainsi que les domaines `meteoverif.fr` et `meteoverif.com`.
- [ ] Après validation de la transition et des vérifications officielles, renommer le dépôt GitHub et actualiser toutes les références à l'ancien nom (application, documentation, workflows, liens, artefacts, APK et Releases lorsque possible).
- [ ] Préserver l'identifiant Android effectif, la clé de signature, les tags et l'historique des Releases.
- [ ] Vérifier les mises à jour automatiques, les liens, les workflows et la compilation sous le nouveau nom.
- [ ] À la toute fin : inventorier les branches restantes, te présenter la liste et supprimer les branches inutiles.

## À étudier ultérieurement — ne pas traiter maintenant
- Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, notamment ICON-D2 et éventuellement ECMWF AIFS.
- Étudier les marées uniquement si les données sont gratuites et peuvent être reliées à la ville sélectionnée.
- Étudier un historique météo : mois en cours, récapitulatif des trois derniers mois et recherche par date et ville.

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests et contrôles de sécurité ; ne fusionner qu'après réussite.
3. Vérifier la version, le `versionCode` et le build signé sur `main`.
4. Vérifier que le workflow de publication est prêt.
5. Fournir systématiquement le **titre exact** et le **tag exact** de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le titre et le tag fournis.
2. Laisser GitHub Actions joindre automatiquement l'APK signé et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Assistant puis utilisateur**
1. Vérifier la Release, les deux fichiers et la somme SHA-256.
2. Confirmer que la version est prête pour le test sur le téléphone HONOR.
3. Après le retour du test, corriger si nécessaire et actualiser cette feuille de route.
