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

## Modifications à contrôler lors du test final

### Contrôles à effectuer par l'assistant avant de te remettre l'APK
- Vérifier le diff complet, les tests Kotlin/Python, les compilations Debug/Release, l'audit des dépendances et le scan complet de secrets.
- Vérifier que les coordonnées de la ville sélectionnée sont rattachées au bon département par geo.api.gouv.fr, sans utiliser le champ régional `admin1`.
- Vérifier que le widget utilise l'adresse officielle du département et que le bouton ouvre la véritable page départementale Météo-France, pas seulement l'adresse technique de la vignette.
- Vérifier l'interprétation du niveau officiel du jour (vert, jaune, orange ou rouge), la gestion des données indisponibles et l'absence de faux niveau vert.
- Vérifier dans le code que le changement de ville invalide les anciennes informations départementales, que le cache est limité dans le temps et que la WebView est arrêtée/libérée hors de Synthèse.
- Vérifier dans le code les corrections d'interface : espacement entre l'état des sources et « En Bref », en-tête « Vent / max » sur deux lignes, titre de section « Modèles et sources écartés » et justification des paragraphes.
- Pour la future méthode Confort / Risque, vérifier les règles, les tests et le maintien de l'ancien algorithme tant que la nouvelle méthode n'est pas validée.

### Contrôles à effectuer par toi sur le téléphone HONOR
- **Résumé — espacement** : vérifier que l'espace entre « Sources avec au moins une donnée exploitable » et « En Bref » est réduit et que l'espacement reste équilibré avec les boutons au-dessus.
- **Évolution sur 24 h — en-tête** : vérifier que « Vent » et « max » sont affichés sur deux lignes, comme l'en-tête Température, sans déformation du tableau ni chevauchement.
- **À propos — hiérarchie des titres** : vérifier que « Modèles et sources écartés » apparaît comme un véritable titre de section, au même niveau que « Fournisseurs météo et licences ».
- **À propos — justification** : vérifier que les paragraphes des modèles/sources écartés ont la même justification et le même rendu que les descriptions des fournisseurs, notamment sur les lignes longues et les espaces entre paragraphes.
- **Vigilance officielle** : vérifier que la vignette et la page ouverte correspondent au département de la ville sélectionnée ; changer de ville pour contrôler que le département est recalculé ; vérifier la couleur du bouton par rapport au niveau officiel du jour et le retour à une couleur neutre si le niveau n'est pas disponible.
- **Confort / Risque — après intégration ultérieure** : vérifier que l'analyse couvre 24 h et regroupe les périodes continues d'au moins 2 h ; que chaque créneau présente deux cartes distinctes (Confort et Risque), chacune avec quatre niveaux numérotés et libellés ; que le vent moyen, les rafales, la chaleur, le froid, le ressenti, la durée d'exposition et l'intensité/durée des pluies sont bien pris en compte ; que les explications sont compréhensibles et qu'un risque élevé ne peut pas être compensé par un bon confort.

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
