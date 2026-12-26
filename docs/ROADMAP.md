# Feuille de route — MeteoVerif

Mise à jour : 26 décembre 2026.

Le dépôt utilise le nom MeteoVerif. Les anciennes Releases, leurs tags et leurs APK sont conservés dans l'historique.

## Reste à faire — MeteoVerif

### Version 0.18.6 en préparation
- Vigilance officielle Météo-France : intégration du widget départemental, du rattachement automatique à la commune et du bouton coloré selon le niveau officiel du jour dans la PR #115 ; revue et contrôles CI à terminer.
- Finaliser la méthode Confort/Risque et sa présentation sur les prochaines 24 heures.
- Effectuer un seul cycle de tests complet sur le téléphone HONOR lorsque toutes les évolutions prévues seront intégrées.

## Évolution des meilleurs créneaux

L'algorithme actuel reste strictement inchangé. AROME 15 min est retiré de l'application et ne participe plus à aucun calcul.

La nouvelle méthode devra couvrir les prochaines 24 heures et distinguer, pour chaque créneau continu d'au moins deux heures :

1. **Confort** : quatre niveaux indépendants, de « Très favorable » à « Déconseillé ».
2. **Risque** : quatre niveaux indépendants, de « Très faible » à « Élevé ».
3. **Prudence en cas de doute** : retenir le niveau de confort le moins favorable et le niveau de risque le plus élevé lorsque les modèles divergent ou que les données sont incertaines.
4. **Vent** : étudier séparément vent moyen et rafales, avec des seuils d'inconfort et de risque.
5. **Température** : étudier chaleur, froid, température ressentie et durée d'exposition.
6. **Pluie** : distinguer pluie faible, moyenne et forte, en tenant compte de l'intensité et de la durée.
7. **Méthode de risque** : s'inspirer des principes de Météo-France et les adapter aux prévisions multi-modèles, sans laisser une moyenne masquer un signal dangereux.
8. **Validation** : tester les règles sur des situations réelles avant de remplacer l'algorithme actuel.

Le confort et le risque restent deux évaluations séparées : un bon confort ne peut jamais compenser un risque important ou élevé.

## Dernière Release publiée

- Titre : `MeteoVerif v0.18.5`
- Tag : `v0.18.5`
- Version Android : `0.18.5` — `versionCode 44`
- Installation et test sur le téléphone HONOR confirmés OK.
- [Consulter la Release v0.18.5](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.5)

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications convenues et effectuer une revue complète du code.
2. Exécuter les tests Kotlin/Python, les compilations Debug/Release, les contrôles de dépendances et le scan complet de secrets.
3. Ne fusionner qu'après réussite des contrôles et vérification du diff complet.
4. Vérifier le build signé sur `main`, le certificat attendu et l'identifiant Android inchangé.
5. Fournir le **titre exact** et le **tag exact** de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le titre et le tag fournis.
2. Laisser GitHub Actions joindre automatiquement `MeteoVerif.apk` et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Assistant puis utilisateur**
1. Vérifier la Release, les deux fichiers et la somme SHA-256.
2. Confirmer que l'APK est prêt pour le test sur le téléphone HONOR.
3. Effectuer le test final sur le téléphone après intégration complète ; corriger les éventuels problèmes avant le chantier suivant.
