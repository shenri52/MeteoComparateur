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

## Limites et prochaines validations

- La liste de départements limitrophes est explicitement configurée par ville ; elle doit être renseignée pour chaque nouvelle commune.
- Si une ressource d'un département voisin est absente, l'erreur est signalée et les autres départements restent exploitables. La ressource du département principal reste obligatoire.
- Une station ne peut être retenue que si elle figure dans les CSV téléchargés et dispose de coordonnées exploitables.
- Les scores ne sont pas encore représentatifs après seulement quelques jours de collecte.
- Les précipitations sont exclues tant que les durées et fenêtres des cumuls observés et prévus ne sont pas strictement comparables.
- Une vérification humaine de la pertinence climatologique des stations (altitude, exposition, environnement) reste utile, au-delà de la seule distance.

## Conclusion

Météo-France / data.gouv.fr constitue la source principale pour les observations horaires françaises. La recherche multi-départements améliore la couverture géographique, tandis que le calcul séparé des deux stations évite de mélanger leurs séries. Les résultats devront être observés sur plusieurs semaines avant de conclure à un classement robuste des modèles.
