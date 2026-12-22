# Audit des sources d'observation pour la fiabilité

État de l'étude : vérification des sources uniquement. Aucune collecte automatique ni modification de l'écran Fiabilité n'est activée à ce stade.

## Objectif

Comparer les prévisions archivées des quatre fournisseurs avec des observations réelles, pour jusqu'à cinq villes choisies par l'utilisateur. Pour chaque ville, proposer les deux stations d'observation les plus proches, avec leur distance, leur type, leur historique et les paramètres réellement disponibles.

## Sources vérifiées

### 1. Météo-France — API Données climatologiques

- Source officielle et prioritaire pour les stations françaises.
- Données horaires archivées sur toute la période disponible de chaque station.
- Accès par station, requêtes asynchrones, fenêtre maximale d'un an par commande.
- API avec compte et authentification OAuth2 ; les identifiants doivent rester dans les secrets GitHub Actions, jamais dans l'APK.
- L'API distingue les stations disponibles, leurs métadonnées et les périodes réellement couvertes. Il faudra interroger ces métadonnées pour chaque station candidate avant de la proposer.
- La fiche data.gouv annonce 100 requêtes/minute et une disponibilité de service de 99,9 %.

Décision : source de référence à privilégier pour les stations officielles et les archives longues. Reste à confirmer par une requête authentifiée l'identifiant API exact de CHAUMONT-SEMOUTIERS et la liste des paramètres disponibles pour cette station.

Documentation :
- https://www.data.gouv.fr/dataservices/api-donnees-climatologiques
- https://confluence-meteofrance.atlassian.net/wiki/spaces/OpenDataMeteoFrance/pages/854261785/API+Cibl+e+Clim+FR

### 2. Infoclimat Open Data — stations officielles et réseau StatIC

Deux stations distinctes sont identifiées à Chaumont (Haute-Marne) :

| Station | Identifiant Infoclimat | Coordonnées | Altitude | Historique annoncé |
|---|---|---:|---:|---|
| CHAUMONT-SEMOUTIERS (Météo-France) | MF52469001 | 48.09 N, 5.05 E | 294 m | Depuis le 17/11/2005 |
| Chaumont (réseau StatIC) | 000WZ | 48.113 N, 5.144 E | 321 m | Depuis le 22/06/2021 |

La station StatIC 000WZ est publiée sous licence **non commerciale (CC BY-NC)**. Elle peut donc convenir à une utilisation personnelle/non lucrative, avec attribution, mais pas à une réutilisation commerciale sans changement d'autorisation.

L'API Open Data Infoclimat :
- nécessite un compte et un jeton API ;
- limite normalement une demande à sept jours consécutifs pour un utilisateur qui n'est pas propriétaire de la station ;
- associe le jeton à l'adresse IP du client (IPv4 selon les retours du forum Infoclimat).

Point bloquant pour GitHub Actions : les adresses IP sortantes des runners hébergés ne sont pas fixes par défaut. Un jeton Infoclimat associé à une IP fixe peut donc échouer depuis les runners GitHub. Il ne faut pas bâtir la collecte sur cette API avant d'avoir validé une solution d'IP stable ou un accès adapté.

Décision : bonne source complémentaire, notamment pour comparer une station amateur locale, mais pas encore validée pour une collecte GitHub Actions autonome.

Documentation :
- https://www.infoclimat.fr/opendata/
- https://www.infoclimat.fr/stations/metadonnees.php?id=000WZ
- https://www.infoclimat.fr/observations-meteo/temps-reel/chaumont-semoutiers/MF52469001.html
- https://forums.infoclimat.fr/f/topic/56709-ouverture-dune-rubrique-open-data-sur-infoclimat/

### 3. NOAA / NCEI — GHCNh

Le dépôt actuel de l'application contient déjà un client NOAA qui :
- télécharge une liste mondiale de stations ;
- filtre les identifiants français commençant par FR ;
- cherche les stations à moins de 80 km ;
- lit les fichiers horaires PSV annuels GHCNh ;
- extrait température et vent en tenant compte des indicateurs qualité.

Le jeu GHCNh est bien une source mondiale officielle d'observations horaires, avec température, vent, rafales, humidité et précipitations selon les stations et les périodes. NOAA signale toutefois une migration de ses services vers le cloud, susceptible d'entraîner des retards d'archivage ou des indisponibilités temporaires.

Limites constatées :
- la récupération de la liste de stations utilisée dans le code n'a pas pu être confirmée depuis l'environnement de vérification ;
- l'identifiant GHCNh de CHAUMONT-SEMOUTIERS n'est donc pas confirmé ;
- la couverture des paramètres et la fraîcheur des données doivent être vérifiées station par station ;
- GHCNh est une archive harmonisée, pas une garantie de relevés disponibles immédiatement après chaque heure.

Décision : source complémentaire intéressante pour les stations françaises présentes dans GHCNh, mais le client actuel doit être validé contre la liste et un fichier PSV réel avant de devenir la source principale.

Documentation :
- https://www.ncei.noaa.gov/products/global-historical-climatology-network-hourly
- https://www.ncei.noaa.gov/access/search/data-search/global-historical-climatology-network-hourly/

## Conséquences pour la sélection des deux stations proches

Ne pas se contenter de la distance géographique. Pour chaque ville, le moteur devra classer les stations candidates en tenant compte de :

1. distance à la commune ou au point choisi ;
2. disponibilité réelle des observations horaires ;
3. historique et continuité des séries ;
4. paramètres disponibles (température, vent, précipitations, humidité) ;
5. qualité et indicateurs de contrôle ;
6. licence et possibilité d'automatisation.

Une station peut être la plus proche sans être la meilleure référence. L'écran devra montrer les deux meilleures candidates et laisser l'utilisateur choisir.

## Règles de comparaison à respecter

- Température : comparer à la même échéance UTC, avec une tolérance temporelle explicite.
- Vent : harmoniser les unités et distinguer vent moyen et rafales.
- Précipitations : ne comparer que des cumuls ayant exactement la même durée et la même fenêtre temporelle. Les cumuls 1 h et 3 h ne doivent pas être mélangés.
- Ne pas considérer une observation absente comme une erreur de prévision.
- Conserver le nombre d'échantillons avec chaque score et ne pas classer un modèle sur quelques mesures seulement.
- Pour la fiabilité générale multi-villes, calculer d'abord un score par ville puis agréger les villes de façon équilibrée.

## Conclusion de l'audit

Ordre recommandé :
1. **Météo-France climatologie horaire** pour les observations officielles archivées et une automatisation durable.
2. **NOAA GHCNh** en complément, après validation technique du client et des stations françaises.
3. **Infoclimat Open Data** pour ajouter des stations StatIC locales, sous réserve de licence, de jeton et de compatibilité IP avec le runner.

Aucune clé, aucun jeton ni secret ne doit être inscrit dans ce document, dans le code public ou dans l'APK.


## Vérification pratique complémentaire du 21/12/2026

Le premier lancement réel du collecteur GitHub Actions a confirmé que la liste NOAA GHCNh est accessible et que deux stations sont géographiquement candidates pour Chaumont :

| Identifiant GHCNh | Nom NOAA | Distance du point Chaumont configuré |
|---|---|---:|
| `FRU52121007` | CHAUMONT | 1,2 km |
| `FRW00034052` | CHAUMONT | 6,7 km |

Les requêtes aux fichiers annuels NOAA pour la station sélectionnée ont répondu HTTP 404. La liste de stations est donc bien récupérée, mais la disponibilité des fichiers d'observations pour ces identifiants n'est **pas validée**. Le collecteur essaie désormais la seconde station si la première ne fournit pas de fichier exploitable. Tant qu'un relevé horaire réel n'est pas téléchargé et contrôlé, aucun score de fiabilité ne doit être affiché comme résultat mesuré.

Le même lancement a récupéré les prévisions AROME France HD et ICON EU via Open-Meteo avec succès. Cela valide les deux sources de prévisions dans le runner GitHub, mais pas encore les observations NOAA.


## Mise à jour du choix des observations — 21/12/2026

La source de référence est désormais le jeu **Données climatologiques de base - horaires** de Météo-France sur data.gouv.fr. Les fichiers sont distribués en CSV compressé par département et période ; les heures métropolitaines sont en UTC et les deux dernières années sont actualisées quotidiennement. Le collecteur interroge les métadonnées du jeu pour retrouver le fichier du département, puis extrait les stations et les mesures horaires.

La station officielle CHAUMONT-SEMOUTIERS est identifiée dans les documents Météo-France sous le numéro de poste **52469001** (48.092167, 5.046000 ; altitude 294 m). Ce numéro est différent des identifiants NOAA précédemment affichés.

**Validation restante :** le collecteur doit encore réussir son premier traitement complet du CSV actuel et confirmer les en-têtes, les unités, les codes qualité, la disponibilité des mesures récentes et les deux stations candidates. Aucun score n'est annoncé avant cette vérification.


### Premier traitement CSV Météo-France réussi

Le workflow de collecte a exécuté le collecteur avec succès le 21/12/2026 :
- CSV sélectionné : `HOR_departement_52_periode_2025-2026` ;
- 369 observations horaires récentes chargées pour la station de référence ;
- station la plus proche : **CHAUMONT-SEMOUTIERS (52469001)** à **7,2 km** du point Chaumont configuré ;
- seconde station candidate : **BOURDONS_SAPC (52061002)** à **16,6 km** ;
- trois sources de prévisions (AROME HD, ICON EU et MET Norway) sans erreur de récupération.

Le statut Météo-France est `ok`. Aucun score n'est encore calculé à cette première collecte : les prévisions enregistrées doivent d'abord atteindre le délai d'observation de 96 heures. Le premier calcul comparatif pourra donc apparaître après maturation des premières échéances.


## État opérationnel consolidé — 22/12/2026

La source utilisée en production est le jeu CSV horaire Météo-France distribué par data.gouv.fr. Le collecteur télécharge les ressources départementales à chaque cycle, extrait les stations et les observations récentes, puis conserve les scores séparément pour chaque station candidate. Pour Chaumont, le périmètre est étendu aux départements 10, 21, 51, 55, 70 et 88 en complément du 52. La recherche retourne les deux stations les plus proches parmi les fichiers effectivement accessibles.

La station de référence est sélectionnée dans l'application et le choix est local à l'appareil. Les deux stations restent calculées séparément dans l'archive afin que le choix ne détruise pas les séries de comparaison. Le classement général reste masqué tant que le seuil d'échantillons défini n'est pas atteint. Les premières statistiques ne peuvent être déclarées valides qu'après accumulation d'au moins 96 heures de recul et d'un échantillon suffisant.

L'API Infoclimat Open Data reste écartée de la collecte automatique tant que la contrainte d'adresse IP et les conditions d'accès ne sont pas résolues. Le scraping de sites météo n'est pas retenu pour les scores de référence.
