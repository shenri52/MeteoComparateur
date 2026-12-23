# Collecte centralisée de fiabilité

## Déclenchement et cadence

Le workflow `.github/workflows/reliability-collection.yml` fonctionne toutes les six heures, à la minute 17 UTC. Il peut aussi être lancé manuellement et ne dépend jamais de l'ouverture de l'application.

Avant chaque collecte, le workflow restaure les trois fichiers de données depuis la branche dédiée `reliability-data`. Le collecteur travaille donc sur le dernier historique publié, puis republie les fichiers consolidés sur cette même branche. Cette branche est la source de vérité pour les archives et le résumé ; les copies présentes sur `main` ne servent que de fichiers initiaux/de secours.

## Communes de référence

Le collecteur interroge l'API officielle geo.api.gouv.fr et sélectionne une seule commune proche du centroïde géographique de chaque département métropolitain. Les points explicitement configurés (Chaumont, Laon et Notre-Dame-de-Monts) restent prioritaires dans leurs départements. Les départements ultramarins sont exclus de ce premier réseau de référence afin de ne pas produire de scores artificiels pour les zones non couvertes par les modèles météo retenus.

Ce réseau d'environ 96 points est un échantillon de référence national, pas une mesure exhaustive de chaque microclimat. Les deux stations Météo-France les plus proches de chaque commune sont recherchées dans le département et dans les deux départements géographiquement les plus proches. Les stations candidates sont limitées à 80 km.

Le fichier `config/reliability-cities.json` contient uniquement les points prioritaires et leurs départements voisins éventuels. Les autres communes sont sélectionnées automatiquement.

## Réutilisation des CSV départementaux

Le catalogue des ressources data.gouv.fr est récupéré une seule fois par exécution. Chaque CSV départemental est téléchargé une seule fois dans un répertoire temporaire du runner, puis relu pour les communes qui utilisent ce département. Les fichiers temporaires ne sont jamais commités.

Une ressource du département principal manquante n'interrompt pas la collecte : les stations des départements voisins restent recherchées. Si aucune station exploitable n'est trouvée dans le rayon de 80 km, le point est conservé avec un statut explicite sans score d'observation. Pour la Corse, les codes géographiques 2A et 2B sont tous deux associés au fichier horaire historique Météo-France `HOR_departement_20` ; ce fichier commun est téléchargé une seule fois et les stations restent sélectionnées séparément autour de chaque commune.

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
- précipitations : MAE, biais et RMSE en mm, uniquement lorsque la prévision et l'observation couvrent exactement une heure complète ;
- pluie événementielle : CSI (Critical Success Index), calculé sur les épisodes annoncés ou observés ; les heures sèches sans pluie annoncée sont exclues du dénominateur.

Un épisode pluvieux commence à 0,1 mm/h. Le CSI vaut hits / (hits + misses + fausses alertes) : il ne récompense donc pas artificiellement les modèles qui annoncent toujours du sec. Les scores événementiels sont séparés selon l'échéance : 0 à 6 h et plus de 6 h jusqu'à 24 h. Chaque horizon attend au moins 12 cas (pluie prévue ou observée) avant d'afficher un CSI ; la pluie étant moins fréquente, cette validation peut demander plusieurs semaines.

Les cumuls Open-Meteo correspondent à l'heure précédente ; les précipitations MET Norway sont associées à l'heure suivante. Le collecteur utilise l'heure de fin de la fenêtre pour retrouver l'observation Météo-France correspondante. Une fenêtre absente, incomplète ou d'une durée différente n'est pas scorée.

Le contrôle qualité Météo-France est appliqué à chaque variable avant comparaison. Pour les pluies horaires, le collecteur lit RR1 (cumul de l'heure précédente, en mm) et son indicateur QRR1. Une valeur absente ou rejetée par le contrôle qualité n'est jamais remplacée par zéro.

Le seuil minimal des scores continus est de 24 observations valides par variable. Les prévisions brutes sont conservées 7 jours : cela couvre le délai d'observation de 96 heures avec environ 3 jours de marge. Les agrégats mensuels consolidés sont conservés indépendamment de cette purge. L'archive brute est compressée en gzip avant stockage. Le workflow avertit si elle dépasse 25 Mio et bloque une publication à partir de 40 Mio ; cette marge évite d'approcher la limite GitHub de 100 Mio et signale une croissance anormale. Cette purge met à jour le fichier courant, mais ne supprime pas les anciennes versions déjà enregistrées dans les commits Git. L'historique Git est volontairement conservé ; aucune réécriture ni suppression d'anciens commits n'est effectuée. Le délai de 96 heures limite le risque d'utiliser des observations encore incomplètes. Les résultats restent indicatifs et doivent être suivis sur plusieurs semaines.

## Fichiers conservés

- `data/reliability-forecasts.json.gz` : prévisions brutes compressées avec rétention de 7 jours. Le collecteur sait lire l'ancien fichier JSON non compressé et le migre lors de la prochaine collecte.
- `data/reliability-aggregates.json` : statistiques mensuelles compactes et clés de déduplication.
- `data/reliability-summary.json` : résumé public consommé par l'application.

Les CSV départementaux ne sont pas stockés dans Git.

## Tests automatisés

Avant chaque collecte, le workflow vérifie la syntaxe Python et exécute les tests unitaires sur :
- normalisation et déduplication des départements ;
- sélection géographique des stations ;
- conservation des communes prioritaires ;
- sélection d'une commune centrale par département métropolitain et exclusion des territoires ultramarins ;
- séparation des scores par station ;
- validation des fenêtres horaires de précipitations.

## Sécurité

Le workflow utilise uniquement le `GITHUB_TOKEN` temporaire de GitHub Actions avec les droits du dépôt. Aucun jeton personnel n'est embarqué dans l'application ou dans les fichiers de données.
