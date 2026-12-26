# Feuille de route — MeteoVerif

Mise à jour : 26 décembre 2026.

Le dépôt utilise le nom MeteoVerif. Les anciennes Releases, leurs tags et leurs APK sont conservés dans l'historique.

## Reste à faire — MeteoVerif

### Corrections en cours — v0.18.5
- Corriger les derniers détails de présentation du Résumé : titre « En Bref », descriptifs des deux cartes « Prochaine », et taille du texte AROME 15 min dans « Prochaine 12h ».
- Retirer le titre redondant « Détail ».
- Clarifier la disponibilité réelle d'AROME 15 min : afficher ses seules échéances utiles, distinguer une erreur API d'une absence de fenêtre horaire complète et vérifier pourquoi certaines villes peuvent ne pas afficher de données.
- Signaler dans l'écran « Synthèse » et dans le README que cette fonctionnalité est en phase de construction et de test et doit être utilisée avec prudence.
- Effectuer la revue complète, les tests, la compilation, l'audit de maintenance et le scan de secrets.

### Après validation technique
- Publier la Release v0.18.5.
- Vérifier l'APK publié et son empreinte SHA-256.
- Effectuer le test final sur le téléphone HONOR après validation de l'APK.

## Évolution des meilleurs créneaux

L'algorithme actuel reste strictement inchangé dans la PR #113. AROME 15 min est exclu de ce calcul.

Pour une étude ultérieure, voici les sujets conservés :

1. **Confort et sécurité** : distinguer un score de confort d'un risque qui ne peut pas être compensé par un bon score.
2. **Vent** : étudier séparément vent moyen et rafales, avec des seuils d'inconfort et de risque.
3. **Température** : étudier chaleur, froid, température ressentie et durée d'exposition.
4. **Vigilance officielle** : étudier l'intégration de la vigilance Météo-France, sans la confondre avec une alerte calculée par l'application.
5. **Consensus des modèles** : éviter de compter AROME HD et AROME 15 min comme deux familles indépendantes.
6. **Validation** : tester les règles sur des situations réelles avant toute modification du calcul.

## Dernière Release publiée

- Titre : `MeteoVerif v0.18.4`
- Tag : `v0.18.4`
- Version Android : `0.18.4` — `versionCode 43`
- Release publiée avec `MeteoVerif.apk` et `SHA256SUMS.txt`.
- Retour de test utilisateur reçu ; les corrections demandées sont en préparation.
- [Consulter la Release v0.18.4](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.4)

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests Kotlin/Python, la compilation Debug/Release, les contrôles de dépendances et le scan complet de secrets.
3. Ne fusionner qu'après réussite des contrôles et vérification du diff complet.
4. Vérifier le build signé sur `main`, le certificat attendu et l'identifiant Android inchangé.
5. Fournir systématiquement le **titre exact** et le **tag exact** de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le titre et le tag fournis.
2. Laisser GitHub Actions joindre automatiquement `MeteoVerif.apk` et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Assistant puis utilisateur**
1. Vérifier la Release, les deux fichiers et la somme SHA-256.
2. Confirmer que l'APK est prêt pour le test sur le téléphone HONOR.
3. Après le retour du test, corriger si nécessaire et actualiser cette feuille de route.
