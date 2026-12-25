# Feuille de route — MeteoVerif

Mise à jour : 25 décembre 2026.

Le dépôt GitHub a été renommé en `shenri52/MeteoVerif`. La Release de transition `v0.18.0` reste conservée sous son titre historique `MeteoComparateur v0.18.0`.

## Reste à faire — MeteoVerif

### Vérifications après renommage
- [ ] Terminer le contrôle du contenu de `SHA256SUMS.txt` de la Release `v0.18.0` et le comparer au SHA-256 de l'APK.
- [ ] Vérifier sur le téléphone HONOR que l'application installée trouve bien les Releases sur le nouveau dépôt et propose une mise à jour.
- [ ] Contrôler les workflows, la compilation, les tests, les contrôles de sécurité et tous les liens après le renommage.
- [ ] À la toute fin : inventorier les branches restantes, présenter la liste et supprimer les branches inutiles.

**Dernière Release publiée :**
- Titre historique : `MeteoComparateur v0.18.0`
- Tag : `v0.18.0`
- [Consulter la Release](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.0)

## À étudier ultérieurement — ne pas traiter maintenant
- Réexaminer les fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, notamment ICON-D2 et éventuellement ECMWF AIFS.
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
