# Collecte centralisée de fiabilité

## Fonctionnement prévu

Le workflow `.github/workflows/reliability-collection.yml` déclenche le collecteur toutes les six heures (minute 17 UTC) ou manuellement. Il ne dépend pas de l'ouverture de l'application.

Le collecteur :
1. lit `config/reliability-cities.json` (maximum cinq villes) ;
2. télécharge les prévisions AROME France HD et ICON EU via Open-Meteo, ainsi que MET Norway / ECMWF via l'API Locationforecast ;
3. récupère via l'API de métadonnées data.gouv.fr le CSV horaire Météo-France du département de chaque ville ;
4. interroge le département de la ville et les départements limitrophes configurés, puis repère les deux stations Météo-France les plus proches sur l'ensemble du périmètre (80 km maximum) ;
5. évalue séparément les deux stations candidates, sans mélanger leurs observations ni leurs scores ;
6. compare les prévisions échues depuis au moins 96 heures avec les observations horaires Météo-France (horodatage UTC) ;
6. met à jour les agrégats mensuels et publie le résumé JSON.

Les CSV Météo-France sont téléchargés temporairement et ne sont pas conservés dans Git. Les prévisions brutes sont conservées 14 jours. Les statistiques mensuelles cumulées (échantillons, MAE, biais, RMSE) sont conservées dans `data/reliability-aggregates.json`. Le résumé consommable par l'application est `data/reliability-summary.json`.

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

Après une première collecte, le résumé expose `station_candidates` avec les deux stations Météo-France candidates, leurs distances, et `selected_station`. Pour définir la station par défaut, ajouter son identifiant Météo-France dans `reference_station_id` pour la ville. L'identifiant doit faire partie des deux candidates retournées.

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
- Les stations candidates sont extraites des CSV horaires du département principal et des départements limitrophes explicitement configurés dans `neighbor_departments`. Un fichier voisin indisponible est signalé sans interrompre la collecte du département principal. La couverture dépend donc de la liste de voisinage renseignée pour chaque ville.
- Le référentiel accepte jusqu'à cinq villes et le collecteur traite chaque ville active. Seule Chaumont est actuellement renseignée ; les autres communes doivent être nommées et géolocalisées avant leur ajout.
- Les scores des deux stations sont calculés séparément. Le choix de station fait dans l'application est local à l'appareil ; il ne modifie pas le référentiel GitHub ni le choix des autres utilisateurs.
- Le premier run réel doit valider les noms exacts des colonnes, les unités et les codes qualité du CSV Météo-France pour les fichiers les plus récents.
- Le déclenchement planifié GitHub Actions fonctionnera après fusion du workflow dans la branche par défaut (`main`).
- L'écran Android Fiabilité lit le résumé central. Les Paramètres permettent de sélectionner jusqu'à cinq villes déjà présentes dans le référentiel ; l'ajout d'une nouvelle ville au référentiel reste une modification de `config/reliability-cities.json`.
- Les résultats ne doivent pas être présentés comme une fiabilité statistique validée avant plusieurs semaines de collecte continue et un contrôle des données observées.

## Sécurité

Aucun jeton GitHub personnel n'est utilisé par l'APK. Le workflow utilise le `GITHUB_TOKEN` temporaire fourni par Actions avec permission `contents: write`. Ne jamais placer un secret personnel dans le dépôt ou le résumé public.


## Station de Chaumont connue

Les fiches publiques Météo-France identifient la station **CHAUMONT-SEMOUTIERS**, numéro de poste **52469001**, aux coordonnées **48.092167, 5.046000**, altitude 294 m. Elle est distincte des identifiants NOAA qui avaient été trouvés auparavant. Le collecteur recherche désormais les stations à partir des données Météo-France du département 52 et ne présume plus que l'identifiant NOAA soit un identifiant Météo-France.


## Extension géographique des stations

Pour Chaumont (52), le collecteur examine aussi les départements limitrophes configurés : Aube (10), Côte-d'Or (21), Marne (51), Meuse (55), Haute-Saône (70) et Vosges (88). Les deux stations les plus proches sont ensuite classées sur l'ensemble des fichiers disponibles. Cette liste doit être adaptée pour chaque nouvelle ville ; elle ne prétend pas remplacer une analyse géographique exhaustive des frontières administratives.

## Tests automatisés

Le workflow exécute les tests unitaires avant chaque collecte : normalisation des codes départementaux, déduplication des départements, sélection géographique des deux stations, respect strict de la station de référence et séparation des scores par station.
