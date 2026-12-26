# Feuille de route — MeteoVerif

Mise à jour : 26 décembre 2026.

Le dépôt utilise le nom MeteoVerif. Les anciennes Releases, leurs tags et leurs APK sont conservés dans l'historique.

## Reste à faire — MeteoVerif

### Modifications en cours — v0.18.4
- Ajouter la source AROME France 15 min via Open-Meteo, sans compte ni clé.
- L'afficher dans les deux tableaux du Résumé et dans le Détail ; préciser sa couverture limitée aux six premières heures.
- Ajouter les synthèses « Prochaine 6h » et « Prochaine 12h » sous forme de tableaux Température / Pluie / Vent avec Min, Max et Écart.
- Renommer les entrées de navigation « Détail » et « Synthèse ».
- Renommer et réorganiser les titres et tableaux de la page Résumé.
- Conserver les règles de calcul actuelles des meilleurs créneaux strictement inchangées.
- Vérifier les caches, les compteurs de sources, les données manquantes, les agrégations et l'absence de régression.

### Après validation technique
- Publier la Release v0.18.4.
- Vérifier l'APK publié et son empreinte SHA-256.
- Effectuer le test final sur le téléphone HONOR après validation de l'APK.

### Évolution des meilleurs créneaux — chantier ultérieur, non commencé
Aucune modification de calcul n'est autorisée dans le chantier actuel. Le sujet restera séparé et devra être étudié avant toute implémentation.

1. **Distinguer confort et sécurité**
   - Conserver un score de confort pour les conditions ordinaires.
   - Ajouter un contrôle de risque indépendant, qui ne peut pas être compensé par un bon score de confort.
   - Prévoir des états explicites : favorable, dégradé/déconseillé, risque important.
   - Ne jamais présenter une alerte calculée par l'application comme une vigilance officielle.

2. **Vent**
   - Étudier séparément le vent moyen et les rafales maximales.
   - Définir des seuils pratiques d'inconfort et des seuils de risque, sans les confondre avec les seuils de vigilance officielle.
   - Conserver les rafales horaires d'AROME HD ou d'une source adaptée ; AROME 15 min standard n'apporte pas de rafales à 10 m.

3. **Température**
   - Étudier chaleur, froid, température ressentie et durée d'exposition.
   - Ne pas assimiler un seuil ponctuel à une vigilance canicule ou grand froid, qui dépend aussi de critères locaux et temporels.
   - Distinguer température inconfortable et situation présentant un risque sanitaire.

4. **Vigilance officielle**
   - Étudier l'API Vigilance de Météo-France : phénomènes, département, niveau et périodes.
   - Vérifier les conditions d'accès, la fraîcheur, la couverture et le comportement en cas d'indisponibilité.
   - Faire primer une vigilance pertinente sur le classement de confort, sans inventer une granularité horaire que la source ne fournit pas.

5. **Consensus et familles de modèles**
   - Ne pas compter AROME HD et AROME 15 min comme deux familles indépendantes.
   - Définir précisément comment une variante à haute fréquence peut affiner une échéance sans doubler artificiellement le poids de Météo-France.
   - Évaluer séparément pluie, vent, rafales et température.

6. **Validation avant décision**
   - Tester les règles sur plusieurs situations réelles : pluie, rafales, vent soutenu, forte chaleur, froid et conditions changeantes.
   - Examiner les faux positifs, les risques manqués et les données manquantes.
   - Fixer les seuils et le comportement d'affichage seulement après cette étude.
   - Présenter une proposition complète avant d'autoriser le moindre changement du calcul.

## Dernière Release publiée et testée

- Titre : `MeteoVerif v0.18.3`
- Tag : `v0.18.3`
- Version Android : `0.18.3` — `versionCode 42`
- Installation et test sur le téléphone HONOR confirmés.
- [Consulter la Release v0.18.3](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.3)

**Vérification historique :** l'empreinte SHA-256 de l'APK v0.18.0 a été vérifiée avec le fichier `SHA256SUMS.txt`.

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
