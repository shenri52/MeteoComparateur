# Audit des sources de fiabilité

Dernière révision : 23/12/2026.

## Source d'observation retenue : Météo-France / data.gouv.fr

Le collecteur utilise le jeu public **Données climatologiques de base - horaires** de Météo-France, distribué en CSV compressés par département et période. Les relevés sont interprétés en UTC. Les indicateurs qualité sont pris en compte pour écarter les mesures non exploitables.

- Jeu de données : https://www.data.gouv.fr/datasets/donnees-climatologiques-de-base-horaires
- Métadonnées des stations : https://www.data.gouv.fr/datasets/informations-sur-les-stations-meteo-france
- Les ressources CSV sont découvertes dynamiquement à partir des métadonnées du jeu ; le collecteur ne fige pas l'URL d'un fichier annuel.

### Chaumont

La station Météo-France **CHAUMONT-SEMOUTIERS** est identifiée sous le numéro **52469001**, aux coordonnées 48.092167 N, 5.046000 E, altitude 294 m. Le premier contrôle opérationnel a aussi identifié **BOURDONS_SAPC**, numéro **52061002**, comme deuxième candidate proche.

Pour réduire le risque de manquer une station située juste de l'autre côté d'une limite administrative, la collecte examine le département principal et les départements limitrophes déclarés dans `neighbor_departments`. Pour Chaumont : 52, 10, 21, 51, 55, 70 et 88. Les deux stations les plus proches sont sélectionnées sur l'ensemble des fichiers effectivement téléchargés, dans un rayon maximal de 80 km.

## Méthode de comparaison

- Prévisions collectées pour la fiabilité : AROME France HD et ICON via Open-Meteo, MET Norway / ECMWF. UKMO Global est affiché dans l'application mais n'entre pas dans le score centralisé.
- Échéances comparées en UTC.
- Délai de prudence : 96 heures après l'échéance.
- Variables scorées : température à 2 m, vitesse moyenne du vent et précipitations horaires lorsque les fenêtres sont compatibles.
- Vent Météo-France converti de m/s en km/h.
- Métriques : MAE, biais (prévision moins observation), RMSE et nombre d'échantillons.
- Les deux stations candidates sont calculées et archivées séparément.
- Le seuil minimal d'affichage d'un score de classement est de 24 échantillons.
- Les moyennes générales sont équilibrées par ville, et non par nombre brut d'observations.

Les données brutes de prévision sont conservées 7 jours. Les agrégats mensuels compacts restent disponibles à long terme. Les CSV d'observation ne sont pas conservés dans le dépôt.

## Choix de la station

Les deux stations candidates sont calculées et archivées séparément. Le résumé général utilise la station candidate la plus proche ; l'application n'expose pas de sélecteur de station dans la version actuelle.

## Sources complémentaires évaluées

### Infoclimat Open Data

Infoclimat dispose de données d'observation intéressantes, notamment des stations du réseau StatIC. Toutefois, l'accès Open Data nécessite un jeton et peut associer ce jeton à une adresse IP. Les runners GitHub hébergés n'offrent pas une adresse IP sortante fixe par défaut. La source n'est donc pas intégrée à la collecte automatisée tant qu'une solution d'accès compatible n'est pas validée.

## Vérification technique des unités et des échéances — 23/12/2026

Cette vérification porte sur les conversions présentes dans le code. Elle ne remplace pas encore le contrôle de séries réelles sur plusieurs jours.

| Source | Température | Vent | Précipitations | Horodatage / fenêtre |
|---|---|---|---|---|
| Météo-France AROME HD via Open-Meteo | °C explicitement demandé | km/h explicitement demandé | mm, cumul de l'heure précédente | L'application demande UTC et des timestamps Unix, puis convertit les instants en heure locale uniquement pour l'affichage. |
| ICON (DWD) via Open-Meteo | °C explicitement demandé | km/h explicitement demandé | mm, cumul de l'heure précédente | Même traitement UTC/timestamps Unix que pour AROME. |
| Infoclimat GFS | Kelvin convertis en °C par soustraction de 273,15 | km/h, pas de conversion nécessaire | mm sur 3 heures | Les clés JSON sont interprétées comme instants ISO ou comme dates locales du fuseau de la ville ; validation multi-jours encore nécessaire. |
| MET Norway / ECMWF | °C | m/s convertis en km/h par multiplication par 3,6 | mm pour la période suivante | Les dates sont lues avec leur décalage UTC. Seule la période `next_1_hours` est utilisée pour la pluie. |
| UKMO Global via Open-Meteo | °C explicitement demandé | km/h explicitement demandé | mm, cumul de l'heure précédente | Données UKMO sous CC BY-SA 4.0 ; retard d'environ 4 h et mise à jour toutes les 6 h. Pas inclus dans le score centralisé. |
| Observations Météo-France | °C | m/s convertis en km/h par multiplication par 3,6 | RR1 en mm lorsque la qualité et la fenêtre horaire sont valides | Dates UTC ; codes qualité appliqués. Licence Ouverte 2.0. |

### Points déjà vérifiés

- Infoclimat documente explicitement la température en Kelvin, le vent moyen en km/h et la pluie en mm sur 3 h ; les conversions actuelles de son client sont cohérentes.
- MET Norway documente le vent en m/s, la température en Celsius et les précipitations en mm sur des périodes `next_1_hours`, `next_6_hours` ou `next_12_hours`. Le facteur 3,6 appliqué au vent est correct.
- Open-Meteo documente la température en °C, le vent en km/h et la pluie horaire comme un cumul de l'heure précédente. L'application demande explicitement les unités, UTC et les timestamps Unix.
- Le collecteur central demande déjà `timezone=UTC` et `wind_speed_unit=kmh` à Open-Meteo ; les horodatages du collecteur sont donc traités indépendamment du fuseau d'affichage du téléphone.

### Anomalies et contrôles à terminer

1. **Contrôle réel multi-jours.** Une revue du code ne prouve pas encore la stabilité des valeurs. Il reste à comparer des relevés sur plusieurs jours, relever les valeurs nulles, les erreurs HTTP, les trous de série et les décalages d'une heure ou de trois heures.
2. **Cache MET Norway.** Le client respecte désormais l'expiration HTTP `Expires` et `Cache-Control: max-age` lorsqu'ils sont fournis, avec un délai minimal local de trois heures correspondant à la moitié de l'intervalle de mise à jour hors zone nordique. Le nettoyage du cache conserve cette date d'expiration. Il reste à confirmer ce comportement sur des réponses réelles.

Références techniques officielles :
- Open-Meteo : https://open-meteo.com/en/docs
- Infoclimat : https://www.infoclimat.fr/api-previsions-meteo.html
- MET Norway : https://api.met.no/doc/locationforecast/datamodel et https://api.met.no/doc/locationforecast/FAQ


## Limites et prochaines validations

- Les départements voisins sont calculés automatiquement à partir des centroïdes, sauf pour les points prioritaires dont les voisins sont explicitement configurés.
- Si une ressource d'un département voisin est absente, l'erreur est signalée et les autres départements restent exploitables. Si le CSV du département principal manque, les stations des départements voisins peuvent être utilisées ; à défaut, le point est conservé sans score d'observation.
- Une station ne peut être retenue que si elle figure dans les CSV téléchargés et dispose de coordonnées exploitables.
- Les scores ne sont pas encore représentatifs après seulement quelques jours de collecte.
- Les précipitations sont exclues tant que les durées et fenêtres des cumuls observés et prévus ne sont pas strictement comparables.
- Une vérification humaine de la pertinence climatologique des stations (altitude, exposition, environnement) reste utile, au-delà de la seule distance.

## Conclusion

Météo-France / data.gouv.fr constitue la source principale pour les observations horaires françaises. Le réseau métropolitain d'une commune par département fournit un échantillon national compact. La recherche multi-départements améliore la couverture autour de chaque point, tandis que le calcul séparé des deux stations évite de mélanger leurs séries. Les résultats devront être observés sur plusieurs semaines avant de conclure à un classement robuste des modèles.


## Conditions d'utilisation vérifiées — 23/12/2026

- **Open-Meteo :** l'API gratuite est réservée à l'usage non commercial. Limites publiées : 10 000 appels/jour, 5 000/heure et 600/minute. Les données AROME et ICON sont sous CC BY 4.0 avec attribution et lien vers la licence. UKMO Global est une exception : CC BY-SA 4.0 et partage à l'identique des produits dérivés.
- **Infoclimat :** usage non commercial ; moins de 5 000 requêtes/24 h et moins d'une requête/seconde ; l'application doit mentionner et lier Infoclimat.
- **MET Norway :** données sous CC BY 4.0 et NLOD 2.0 ; attribution, User-Agent identifiable avec moyen de contact, respect des en-têtes de cache et des intervalles de requête. Confidentialité : MET Norway recommande un proxy pour masquer l'IP et les coordonnées des utilisateurs. Sa FAQ autorise néanmoins l'accès direct pour les volumes modérés et comprend les contraintes des développeurs non commerciaux sans budget. L'accès direct actuel, à faible volume et sans appels en arrière-plan, est donc acceptable ; le proxy reste une amélioration facultative de confidentialité.
- **Météo-France / data.gouv.fr :** observations horaires sous Licence Ouverte 2.0, avec attribution Météo-France.

L'application est personnelle, gratuite et sans publicité : l'usage actuel respecte les restrictions non commerciales d'Open-Meteo et d'Infoclimat. La réserve restante concerne la recommandation MET Norway d'interposer un proxy entre l'application mobile et son API. Une évolution vers la publicité, un abonnement ou un usage professionnel nécessiterait une nouvelle vérification et probablement une offre adaptée.
