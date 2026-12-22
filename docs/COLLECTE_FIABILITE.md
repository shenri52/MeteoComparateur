# Collecte centralisée de fiabilité

## Déclenchement et cadence

Le workflow `.github/workflows/reliability-collection.yml` fonctionne toutes les six heures, à la minute 17 UTC. Il peut aussi être lancé manuellement et ne dépend jamais de l'ouverture de l'application.

## Communes de référence

Le collecteur interroge l'API officielle geo.api.gouv.fr et sélectionne trois communes par département :
- la commune la plus peuplée comme point de départ ;
- deux autres communes choisies pour maximiser leur éloignement géographique par rapport aux points déjà retenus, parmi les communes les plus peuplées ;
- les communes déjà configurées explicitement (Chaumont, Laon et Notre-Dame-de-Monts) sont conservées comme points prioritaires dans leur département.

Les départements sont ainsi suivis sans ajout manuel depuis l'application. Les deux stations Météo-France les plus proches de chaque commune sont recherchées dans le département et dans les deux départements géographiquement les plus proches. Les stations candidates sont limitées à 80 km.

Le fichier `config/reliability-cities.json` contient les points de référence prioritaires et le paramètre `reference_communes_per_department`. Il ne contient plus une liste exhaustive à maintenir manuellement.

## Réutilisation des CSV départementaux

Le catalogue des ressources data.gouv.fr est récupéré une seule fois par exécution. Chaque CSV départemental est téléchargé une seule fois dans un répertoire temporaire du runner, puis relu pour les communes qui utilisent ce département. Les fichiers temporaires ne sont jamais commités.

La ressource du département principal est obligatoire pour une commune. Une ressource voisine indisponible est signalée sans interrompre les autres communes.

## Cycle de collecte

Pour chacune des communes :
1. récupération des prévisions AROME France HD et ICON EU via Open-Meteo, ainsi que MET Norway ;
2. chargement des observations horaires Météo-France des départements concernés ;
3. déduplication des stations par identifiant et sélection des deux stations les plus proches dans un rayon de 80 km ;
4. conservation séparée des observations et des scores de chaque station ;
5. comparaison des prévisions avec les observations après 96 heures de recul ;
6. consolidation des agrégats mensuels et publication du résumé JSON.

## Fenêtres et indicateurs

Les indicateurs sont calculés séparément :
- température : MAE, biais et RMSE en °C ;
- vent : MAE, biais et RMSE en km/h ;
- précipitations : MAE, biais et RMSE en mm, uniquement lorsque la prévision et l'observation couvrent exactement une heure complète.

Les cumuls Open-Meteo correspondent à l'heure précédente ; les précipitations MET Norway sont associées à l'heure suivante. Le collecteur utilise l'heure de fin de la fenêtre pour retrouver l'observation Météo-France correspondante. Une fenêtre absente, incomplète ou d'une durée différente n'est pas scorée.

Le contrôle qualité Météo-France est appliqué à chaque variable avant comparaison. Pour les pluies horaires, le collecteur lit RR1 (cumul de l'heure précédente, en mm) et son indicateur QRR1. Une valeur absente ou rejetée par le contrôle qualité n'est jamais remplacée par zéro.

Le seuil minimal de classement est de 24 échantillons valides par variable. Le délai de 96 heures limite le risque d'utiliser des observations encore incomplètes. Les résultats restent indicatifs et doivent être suivis sur plusieurs semaines.

## Fichiers conservés

- `data/reliability-forecasts.json` : prévisions brutes avec rétention de 14 jours.
- `data/reliability-aggregates.json` : statistiques mensuelles compactes et clés de déduplication.
- `data/reliability-summary.json` : résumé public consommé par l'application.

Les CSV départementaux ne sont pas stockés dans Git.

## Tests automatisés

Avant chaque collecte, le workflow vérifie la syntaxe Python et exécute les tests unitaires sur :
- normalisation et déduplication des départements ;
- sélection géographique des stations ;
- conservation des communes prioritaires ;
- génération de trois communes par département ;
- séparation des scores par station ;
- validation des fenêtres horaires de précipitations.

## Sécurité

Le workflow utilise uniquement le `GITHUB_TOKEN` temporaire de GitHub Actions avec les droits du dépôt. Aucun jeton personnel n'est embarqué dans l'application ou dans les fichiers de données.
