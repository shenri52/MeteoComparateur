# Architecture envisagée

## Principes

Application Android native en Kotlin, sans serveur personnel et avec une architecture suffisamment modulaire pour ajouter ou retirer une source sans réécrire l'interface.

## Modules logiques

- **ui** : écrans, navigation, cartes fournisseurs, tableau horaire et paramètres.
- **domain** : modèles météo communs, unités et règles de comparaison.
- **data** : orchestration des chargements, cache local et dépôts.
- **providers** : un adaptateur indépendant par fournisseur.
- **security** : stockage et lecture sécurisés des identifiants.
- **location** : recherche de ville et coordonnées sélectionnées. La première implémentation utilise Open-Meteo Geocoding (`/v1/search`) avec le filtre France ; elle conserve l'identifiant GeoNames, la latitude, la longitude, le pays et le fuseau horaire.

Cette séparation est logique ; elle ne préjuge pas encore du découpage final en modules Gradle.

## Recherche de ville

La recherche de commune est effectuée à la demande de l'utilisateur via l'API Open-Meteo Geocoding, sans clé pour l'usage non commercial. Les résultats sont basés sur GeoNames. L'application doit afficher l'attribution de la source de géocodage. La sélection conserve localement le nom, l'identifiant de lieu, les coordonnées et le fuseau horaire ; aucune géolocalisation continue n'est utilisée.

## Contrat commun d'un fournisseur

Chaque adaptateur devra pouvoir :

- indiquer son nom et les informations d'attribution ;
- indiquer si une configuration ou un identifiant est nécessaire ;
- vérifier sa configuration ;
- récupérer les prévisions pour les coordonnées demandées ;
- convertir la réponse dans le modèle commun ;
- signaler clairement une erreur, une limitation de quota ou une donnée indisponible.

L'orchestrateur interroge les fournisseurs indépendamment. Une erreur chez l'un ne doit pas empêcher l'affichage des autres.

## Modèle de données commun

Les données normalisées devront conserver au minimum :

- fournisseur ;
- modèle météorologique, lorsqu'il est connu ;
- coordonnées de la ville ;
- date/heure de validité de chaque échéance ;
- température et unité d'origine/normalisée ;
- précipitations et probabilité lorsqu'elles sont disponibles ;
- vent, direction et rafales lorsqu'ils sont disponibles ;
- heure de récupération ;
- fuseau horaire utilisé ;
- attribution et lien vers la source.

Les champs absents restent absents : aucune valeur ne doit être inventée.

## Fournisseurs déjà connectés

- **Open-Meteo** : conditions actuelles et prévisions horaires pour la ville sélectionnée.
- **MET Norway Locationforecast** : prévisions horaires pour les échéances fournies par le flux, avec température, humidité, vent et précipitations de la prochaine heure lorsqu'elles sont disponibles.
- Les vitesses de vent MET Norway, livrées en m/s, sont converties en km/h pour l'affichage.
- MET Norway exige un User-Agent identifiable. L'application utilise l'URL publique du dépôt comme identifiant.
- Le cache local MET Norway dure trois heures, conformément à la fréquence maximale de requête recommandée hors zone nordique.
- L'interface affiche séparément les échéances horaires de chaque fournisseur dans des listes horizontales. Les échéances MET Norway peuvent être espacées différemment (notamment au-delà des premières heures) ; l'alignement strict entre fournisseurs reste à réaliser.

## Actualisation et cache

- Chargement à l'ouverture de l'application.
- Actualisation manuelle par bouton.
- Pas de WorkManager, alarme ou service en arrière-plan pour la météo en V1.
- Cache local avec durée de validité configurable par source selon ses conditions.\n- Actualisation à l'ouverture et à la reprise de l'application, ainsi que par action manuelle.
- Éviter les appels si les données en cache sont encore valides.
- Afficher l'heure de dernière récupération et l'état de chaque source.

## Sécurité

Les identifiants saisis dans l'application sont conservés localement. Android Keystore protège les clés cryptographiques utilisées pour protéger ces données.

Les identifiants nécessaires uniquement au développement ne sont jamais commités. Une clé incluse dans l'APK reste extractible et ne constitue pas un secret serveur.

## Tests

- Tests unitaires de conversion par fournisseur à partir de réponses d'exemple anonymisées.
- Tests d'alignement horaire et de fuseau.
- Tests des erreurs réseau, réponses incomplètes et quotas.
- Tests vérifiant qu'une source en échec ne bloque pas les autres.
- Tests vérifiant l'absence de récupération périodique en arrière-plan.
