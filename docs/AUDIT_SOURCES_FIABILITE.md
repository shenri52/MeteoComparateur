# Audit des sources de fiabilité

Dernière révision : 22/12/2026.

## Source d'observation retenue : Météo-France / data.gouv.fr

Le collecteur utilise le jeu public **Données climatologiques de base - horaires** de Météo-France, distribué en CSV compressés par département et période. Les relevés sont interprétés en UTC. Les indicateurs qualité sont pris en compte pour écarter les mesures non exploitables.

- Jeu de données : https://www.data.gouv.fr/datasets/donnees-climatologiques-de-base-horaires
- Métadonnées des stations : https://www.data.gouv.fr/datasets/informations-sur-les-stations-meteo-france
- Les ressources CSV sont découvertes dynamiquement à partir des métadonnées du jeu ; le collecteur ne fige pas l'URL d'un fichier annuel.

### Chaumont

La station Météo-France **CHAUMONT-SEMOUTIERS** est identifiée sous le numéro **52469001**, aux coordonnées 48.092167 N, 5.046000 E, altitude 294 m. Le premier contrôle opérationnel a aussi identifié **BOURDONS_SAPC**, numéro **52061002**, comme deuxième candidate proche.

Pour réduire le risque de manquer une station située juste de l'autre côté d'une limite administrative, la collecte examine le département principal et les départements limitrophes déclarés dans `neighbor_departments`. Pour Chaumont : 52, 10, 21, 51, 55, 70 et 88. Les deux stations les plus proches sont sélectionnées sur l'ensemble des fichiers effectivement téléchargés, dans un rayon maximal de 80 km.

## Méthode de comparaison

- Prévisions collectées : AROME France HD et ICON EU via Open-Meteo, MET Norway / ECMWF.
- Échéances comparées en UTC.
- Délai de prudence : 96 heures après l'échéance.
- Variables actuellement scorées : température à 2 m et vitesse moyenne du vent.
- Vent Météo-France converti de m/s en km/h.
- Métriques : MAE, biais (prévision moins observation), RMSE et nombre d'échantillons.
- Les deux stations candidates sont calculées et archivées séparément.
- Le seuil minimal d'affichage d'un score de classement est de 24 échantillons.
- Les moyennes générales sont équilibrées par ville, et non par nombre brut d'observations.

Les données brutes de prévision sont conservées 14 jours. Les agrégats mensuels compacts restent disponibles à long terme. Les CSV d'observation ne sont pas conservés dans le dépôt.

## Choix de la station

L'application propose les deux stations candidates et mémorise le choix sur le téléphone. Ce choix filtre les statistiques affichées sur cet appareil ; il ne modifie pas le référentiel central et n'affecte pas les autres utilisateurs. Les deux séries restent archivées afin de pouvoir changer de référence sans perdre les mesures déjà collectées.

## Sources complémentaires évaluées

### Infoclimat Open Data

Infoclimat dispose de données d'observation intéressantes, notamment des stations du réseau StatIC. Toutefois, l'accès Open Data nécessite un jeton et peut associer ce jeton à une adresse IP. Les runners GitHub hébergés n'offrent pas une adresse IP sortante fixe par défaut. La source n'est donc pas intégrée à la collecte automatisée tant qu'une solution d'accès compatible n'est pas validée.

### NOAA / NCEI GHCNh

NOAA GHCNh est une archive mondiale utile en complément. Le projet a cependant retenu Météo-France comme référence prioritaire pour les stations françaises, afin d'éviter de confondre les identifiants NOAA et les identifiants de postes Météo-France. NOAA pourra être réévalué en source secondaire après validation des correspondances station par station.

### Sites météo et scraping

Plein Champ et Météociel ne sont pas utilisés pour les scores de référence. Une extraction de pages Web serait trop fragile pour constituer une vérité terrain. Une API documentée et des conditions d'utilisation compatibles seront nécessaires avant toute intégration.

## Vérification technique des unités et des échéances — 22/12/2026

Cette vérification porte sur les conversions présentes dans le code. Elle ne remplace pas encore le contrôle de séries réelles sur plusieurs jours.

| Source | Température | Vent | Précipitations | Horodatage / fenêtre |
|---|---|---|---|---|
| Météo-France AROME HD via Open-Meteo | °C | km/h par défaut de l'API | mm, cumul de l'heure précédente | L'application transforme actuellement les heures locales renvoyées en instants. Le collecteur central, lui, demande UTC explicitement. |
| Météo Allemagne ICON EU via Open-Meteo | °C | km/h par défaut de l'API | mm, cumul de l'heure précédente | Même traitement que pour AROME. |
| Infoclimat GFS | Kelvin convertis en °C par soustraction de 273,15 | km/h, pas de conversion nécessaire | mm sur 3 heures | Les clés JSON sont d'abord interprétées comme instants ISO, sinon comme dates locales du fuseau de la ville. Le fuseau exact des clés doit encore être confirmé sur plusieurs réponses réelles. |
| MET Norway / ECMWF | °C | m/s convertis en km/h par multiplication par 3,6 | mm pour la période suivante | Les dates sont lues avec leur décalage UTC. L'application n'utilise que `next_1_hours` pour la pluie ; si seule une période de 6 h existe, la pluie reste absente plutôt que d'être artificiellement transformée en cumul horaire. |
| Observations Météo-France | °C | m/s convertis en km/h par multiplication par 3,6 | Non utilisée actuellement dans le score | Les dates du collecteur sont interprétées en UTC ; les codes qualité filtrent les mesures non exploitables. |

### Points déjà vérifiés

- Infoclimat documente explicitement la température en Kelvin, le vent moyen en km/h et la pluie en mm sur 3 h ; les conversions actuelles de son client sont cohérentes.
- MET Norway documente le vent en m/s, la température en Celsius et les précipitations en mm sur des périodes `next_1_hours`, `next_6_hours` ou `next_12_hours`. Le facteur 3,6 appliqué au vent est correct.
- Open-Meteo documente la température en °C, le vent en km/h par défaut et la pluie horaire comme un cumul de l'heure précédente. Le code de l'application s'appuie encore sur les unités par défaut ; il sera préférable de les demander explicitement.
- Le collecteur central demande déjà `timezone=UTC` et `wind_speed_unit=kmh` à Open-Meteo ; les horodatages du collecteur sont donc traités indépendamment du fuseau d'affichage du téléphone.

### Anomalies et contrôles à terminer

1. **Changement d'heure (Open-Meteo, application Android).** L'application demande actuellement les heures dans le fuseau local puis reconstruit les instants depuis des dates locales sans offset. La documentation Open-Meteo précise que l'offset renvoyé est fixe dans la réponse, même si un changement d'heure intervient dans la période. Il faut passer la récupération de l'application en timestamps Unix/UTC, puis convertir uniquement pour l'affichage. C'est un correctif à faire avant de déclarer l'alignement horaire totalement robuste.
2. **Cumul de pluie Infoclimat.** Le tableau actuel découpe les 24 h en blocs de 3 h à partir de l'heure de départ de l'application, alors que les cumuls Infoclimat sont des fenêtres de 3 h propres à ses échéances. Le code doit comparer des fenêtres strictement identiques et exclure les périodes qui chevauchent le début ou la fin de l'horizon.
3. **Précipitations dans la fiabilité.** Le collecteur central ne score aujourd'hui que température et vent. Il faut d'abord extraire les observations horaires de pluie avec leurs indicateurs qualité, puis agréger les observations et prévisions sur des fenêtres identiques avant d'ajouter un score.
4. **Contrôle réel multi-jours.** Une revue du code ne prouve pas encore la stabilité des valeurs. Il reste à comparer des relevés sur plusieurs jours, relever les valeurs nulles, les erreurs HTTP, les trous de série et les décalages d'une heure ou de trois heures.

Références techniques officielles :
- Open-Meteo : https://open-meteo.com/en/docs
- Infoclimat : https://www.infoclimat.fr/api-previsions-meteo.html
- MET Norway : https://api.met.no/doc/locationforecast/datamodel et https://api.met.no/doc/locationforecast/FAQ

## Limites et prochaines validations

- La liste de départements limitrophes est explicitement configurée par ville ; elle doit être renseignée pour chaque nouvelle commune.
- Si une ressource d'un département voisin est absente, l'erreur est signalée et les autres départements restent exploitables. La ressource du département principal reste obligatoire.
- Une station ne peut être retenue que si elle figure dans les CSV téléchargés et dispose de coordonnées exploitables.
- Les scores ne sont pas encore représentatifs après seulement quelques jours de collecte.
- Les précipitations sont exclues tant que les durées et fenêtres des cumuls observés et prévus ne sont pas strictement comparables.
- Une vérification humaine de la pertinence climatologique des stations (altitude, exposition, environnement) reste utile, au-delà de la seule distance.

## Conclusion

Météo-France / data.gouv.fr constitue la source principale pour les observations horaires françaises. La recherche multi-départements améliore la couverture géographique, tandis que le calcul séparé des deux stations évite de mélanger leurs séries. Les résultats devront être observés sur plusieurs semaines avant de conclure à un classement robuste des modèles.
