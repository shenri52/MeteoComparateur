# MeteoComparateur

Application Android native et gratuite permettant de comparer les prévisions météorologiques de plusieurs fournisseurs pour **une seule ville sélectionnée à la fois**.

## Objectifs de la première version

- Afficher les prévisions de chaque fournisseur séparément.
- Comparer les prévisions heure par heure.
- Permettre de choisir et remplacer la ville suivie.
- Actualiser les données uniquement à l'ouverture de l'application ou sur action de l'utilisateur.
- Ne lancer aucun service météo en arrière-plan et aucune actualisation périodique.
- Conserver localement les dernières données utiles pour limiter les requêtes et la consommation de batterie.
- Ne dépendre d'aucun serveur personnel ni d'aucun service payant.

## Fournisseurs envisagés

- Météo-France
- Infoclimat
- MET Norway
- Open-Meteo (modèle explicitement identifié, par exemple ECMWF)

L'intégration de chaque fournisseur dépendra de la disponibilité de son API, de ses conditions d'accès, de ses quotas et de ses obligations d'attribution. Aucun fournisseur ne sera intégré par extraction fragile de pages Web.

## Identifiants API

Aucune clé ni aucun jeton personnel ne doit être ajouté au dépôt.

Lorsqu'un fournisseur exige une authentification gratuite, chaque utilisateur configure ses propres identifiants dans l'application Android. Les identifiants seront stockés localement de façon sécurisée. Les clés intégrées dans une APK ne peuvent pas être considérées comme secrètes.

Le fichier `secrets.properties.example` est un modèle sans véritable secret. Le fichier local `secrets.properties` est ignoré par Git.

## Principes techniques

- Android natif avec Kotlin.
- Architecture modulaire : un adaptateur indépendant par fournisseur.
- Modèle interne commun pour harmoniser les unités et les horaires.
- Gestion indépendante des erreurs : l'indisponibilité d'une source ne bloque pas les autres.
- Stockage local limité aux paramètres et au cache des dernières réponses.
- Pas d'historique météorologique en version 1.

## État du projet

Le socle Android est en place sur la branche `feature/android-foundation` : projet Gradle/Kotlin, première activité et interface de test, saisie et mémorisation locale du nom de la ville, ainsi que compilation automatique de l'APK par GitHub Actions.

L'APK a été installée avec succès sur le téléphone de test via ADB. Les difficultés rencontrées avec l'installation directe depuis le gestionnaire de fichiers restent à diagnostiquer séparément et ne bloquent donc plus la poursuite du développement.

**Fonctionnalités encore à réaliser :** recherche et sélection réelle d'une ville avec ses coordonnées, intégration des fournisseurs météo, affichage des prévisions et comparaison horaire. L'interface actuelle est une base de test et n'affiche pas encore de véritables données météo.

## Documentation

- [Cahier des charges](docs/CAHIER_DES_CHARGES.md)
- [Architecture envisagée](docs/ARCHITECTURE.md)
- [Fournisseurs et conditions d'accès](docs/FOURNISSEURS.md)
- [Guide pas-à-pas pour créer les accès API gratuits](docs/GUIDE_CONFIGURATION_API.md)
- [Compilation automatique de l'APK et publication des Releases](docs/BUILD_ET_RELEASE.md)
