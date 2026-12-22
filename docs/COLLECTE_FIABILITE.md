# Collecte centralisée de fiabilité

## Déclenchement

Le workflow `.github/workflows/reliability-collection.yml` se déclenche toutes les six heures, à la minute 17 UTC, et peut aussi être lancé manuellement. Il ne dépend pas de l'ouverture de l'application.

## Cycle de collecte

Pour chaque ville active de `config/reliability-cities.json` :

1. Le collecteur télécharge les prévisions horaires AROME France HD et ICON EU via Open-Meteo, ainsi que MET Norway / ECMWF.
2. Il récupère la liste des ressources du jeu Météo-France « Données climatologiques de base - horaires ».
3. Il télécharge le CSV du département principal puis ceux listés dans `neighbor_departments`.
4. Il extrait les coordonnées des stations, les observations récentes, les unités et les codes qualité.
5. Il fusionne les stations issues de tous les départements, élimine les doublons par identifiant et retient les deux plus proches dans un rayon de 80 km.
6. Il évalue chaque station séparément ; aucune observation ni aucun score n'est mélangé entre deux stations.
7. Il compare les prévisions aux observations correspondantes après un délai de 96 heures.
8. Il met à jour les agrégats mensuels et le résumé JSON consommé par l'application.

La ressource du département principal est obligatoire. Une ressource voisine indisponible est signalée dans le résumé mais ne bloque pas la collecte des autres départements.

## Référentiel des villes

Le fichier `config/reliability-cities.json` accepte cinq villes actives au maximum. Chaque entrée doit contenir :
- un identifiant stable ;
- un nom ;
- le code du département principal ;
- latitude et longitude du point de référence ;
- éventuellement une liste `neighbor_departments` ;
- éventuellement `reference_station_id` pour définir la station par défaut.

Exemple de configuration pour Chaumont :

```json
{
  "id": "chaumont-52",
  "name": "Chaumont",
  "department": "Haute-Marne (52)",
  "department_code": "52",
  "neighbor_departments": ["10", "21", "51", "55", "70", "88"],
  "latitude": 48.111,
  "longitude": 5.139,
  "timezone": "Europe/Paris",
  "enabled": true
}
```

L'application permet de sélectionner jusqu'à cinq villes déjà présentes dans le résumé central. Cette sélection est locale et ne crée pas une nouvelle collecte. Pour ajouter une commune au suivi central, il faut l'ajouter au fichier de configuration puis laisser le workflow effectuer une collecte.

## Données conservées

- Les CSV Météo-France sont téléchargés temporairement sur le runner et ne sont pas commités.
- Les prévisions brutes sont conservées 14 jours.
- Les scores mensuels compacts sont conservés dans `data/reliability-aggregates.json`.
- Le résumé destiné à l'application est `data/reliability-summary.json`.

## Métriques et prudence

Les métriques actuelles portent sur la température et le vent :
- MAE : erreur absolue moyenne ; plus bas est meilleur.
- Biais : prévision moins observation ; positif signifie une surestimation.
- RMSE : pénalise davantage les erreurs importantes.
- Chaque score conserve le nombre d'échantillons.

Le délai de 96 heures réduit les risques de comparer des prévisions à des observations encore incomplètes. Le seuil minimal de 24 échantillons empêche de présenter un score trop fragile comme un classement fiable. Les résultats doivent néanmoins être observés sur plusieurs semaines.

Les précipitations ne sont pas encore scorées : les fenêtres de cumul des différents modèles et des observations doivent être harmonisées avant comparaison.

## Tests automatisés

Avant chaque collecte, le workflow exécute :
- la compilation syntaxique du collecteur Python ;
- les tests unitaires de normalisation et déduplication des départements ;
- les tests de sélection géographique des stations ;
- les tests de respect strict de la station de référence ;
- les tests de séparation des scores par station.

## Sécurité

Le workflow utilise le `GITHUB_TOKEN` temporaire fourni par GitHub Actions avec les droits nécessaires au dépôt. Aucun jeton personnel n'est intégré à l'APK, au code source ou au résumé public.
