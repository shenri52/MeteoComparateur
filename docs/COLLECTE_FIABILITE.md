# Collecte centralisée de fiabilité

## Fonctionnement prévu

Le workflow `.github/workflows/reliability-collection.yml` déclenche le collecteur toutes les six heures (minute 17 UTC) ou manuellement. Il ne dépend pas de l'ouverture de l'application.

Le collecteur :
1. lit `config/reliability-cities.json` (maximum cinq villes) ;
2. télécharge les prévisions AROME France HD et ICON EU via Open-Meteo, ainsi que MET Norway / ECMWF via l'API Locationforecast ;
3. repère les deux stations NOAA GHCNh les plus proches à moins de 80 km ;
4. utilise la station sélectionnée dans la configuration, ou la plus proche par défaut ;
5. compare les prévisions échues depuis au moins 96 heures avec les observations horaires NOAA ;
6. met à jour les agrégats mensuels et publie le résumé JSON.

Les téléchargements NOAA ne sont pas conservés dans Git. Les prévisions brutes sont conservées 14 jours. Les statistiques mensuelles cumulées (échantillons, MAE, biais, RMSE) sont conservées dans `data/reliability-aggregates.json`. Le résumé consommable par l'application est `data/reliability-summary.json`.

## Ajouter une ville

Ajouter une entrée dans `config/reliability-cities.json` :

```json
{
  "id": "metz-57",
  "name": "Metz",
  "department": "Moselle (57)",
  "latitude": 49.1193,
  "longitude": 6.1757,
  "timezone": "Europe/Paris",
  "enabled": true
}
```

Ne pas dépasser cinq entrées actives. Les coordonnées doivent être celles du point de référence retenu pour la commune (centre ou lieu explicitement choisi).

Après une première collecte, le résumé expose `station_candidates` avec les deux stations NOAA candidates, leurs distances, et `selected_station`. Pour imposer la seconde station, ajouter son identifiant GHCNh dans `reference_station_id` pour la ville. L'identifiant doit faire partie des deux candidates retournées.

## Interprétation des scores

- MAE : erreur absolue moyenne ; plus bas est meilleur.
- Biais : prévision moins observation ; positif = surestimation.
- RMSE : pénalise davantage les erreurs importantes.
- Chaque métrique expose son nombre d'échantillons.
- Une ville ne doit pas être comparée sur un faible échantillon ; le seuil indicatif de classement est de 24 échantillons par variable.
- La future fiabilité générale doit d'abord calculer un score par ville, puis moyenner les scores des villes à poids égal. Ne pas agréger tous les échantillons bruts ensemble, ce qui surpondérerait les villes les mieux instrumentées.

Les précipitations sont volontairement exclues : il faut encore harmoniser les fenêtres de cumul des modèles et des stations.

## Limites connues et étapes de validation

- Le collecteur actuel couvre AROME France HD, ICON EU et MET Norway / ECMWF. Infoclimat n'est pas encore collecté.
- L'API Infoclimat lie son jeton à une adresse IP ; les runners GitHub hébergés ne garantissent pas une IP sortante fixe. Ne pas intégrer cette source tant qu'un accès compatible n'est pas validé.
- Les stations candidates sont NOAA GHCNh uniquement. La recherche des stations officielles Météo-France (dont CHAUMONT-SEMOUTIERS) via l'API climatologique et le choix de la meilleure source ne sont pas encore intégrés.
- La collecte NOAA doit être vérifiée par un premier run réel : format actuel de la liste des stations, disponibilité des fichiers PSV, identifiants français et fraîcheur des données.
- Les déclenchements planifiés GitHub Actions ne fonctionnent que sur la branche par défaut (`main`). Tant que les changements restent sur `feature/android-foundation`, seuls les pushes de validation et les lancements manuels depuis cette branche sont possibles.
- L'écran Android Fiabilité utilise encore l'ancien historique local. Il reste à le connecter à `reliability-summary.json`, puis à ajouter dans l'application l'interface de sélection des cinq villes et de leurs stations.
- Les résultats ne doivent pas être présentés comme une fiabilité statistique validée avant plusieurs semaines de collecte continue et un contrôle des données observées.

## Sécurité

Aucun jeton GitHub personnel n'est utilisé par l'APK. Le workflow utilise le `GITHUB_TOKEN` temporaire fourni par Actions avec permission `contents: write`. Ne jamais placer un secret personnel dans le dépôt ou le résumé public.
