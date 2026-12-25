# Feuille de route — MeteoVerif

Mise à jour : 25 décembre 2026.

Le dépôt GitHub et les références principales du projet utilisent désormais le nom MeteoVerif. Les anciennes Releases, leurs tags et leurs APK sont conservés dans l'historique.

## Reste à faire — MeteoVerif

- Terminer la revue et les vérifications de la PR #110 : préparation unique des données météo, validation des valeurs, récupération des caches invalides et actualisation cohérente des fournisseurs.
- Après fusion, vérifier les contrôles sur `main` et le build signé.
- Préparer puis publier la Release `MeteoVerif v0.18.2` (tag `v0.18.2`), puis vérifier son APK et son empreinte SHA-256.
- Effectuer le test final sur le téléphone HONOR après validation complète.

L'application reste volontairement limitée à ses fonctions actuelles : aucune évolution fonctionnelle supplémentaire n'est prévue.

**Dernière Release publiée et testée :**
- Titre : `MeteoVerif v0.18.1`
- Tag : `v0.18.1`
- Version Android : `0.18.1` — `versionCode 40`
- Installation sur le téléphone HONOR confirmée.
- Mise à jour déclenchée depuis « Vérifier les mises à jour » dans l'application : fonctionnement confirmé.
- [Consulter la Release](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.1)

**Vérification historique de la Release v0.18.0 :**
- Empreinte SHA-256 de l'APK vérifiée avec le fichier `SHA256SUMS.txt`.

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
