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

- Infoclimat (API de prévisions GFS)
- MET Norway
- Open-Meteo (modèle explicitement identifié, par exemple ECMWF)
- Météo-France (connecteur à intégrer après validation de l'API de prévisions adaptée)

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

Le socle Android est en place sur `main` : projet Gradle/Kotlin, interface de test et compilation automatique de l'APK par GitHub Actions. La recherche de ville est désormais intégrée : l'utilisateur peut rechercher une commune française, choisir parmi plusieurs résultats et enregistrer localement son nom, ses coordonnées géographiques et son fuseau horaire.

La recherche de ville utilise l'API de géocodage Open-Meteo. L'application propose deux vues : un **Résumé** (tableau comparatif, évolution des températures et comparaison des précipitations) et un **Détail horaire** présentant les quatre modèles les uns sous les autres en pleine largeur, avec défilement horaire synchronisé. Les fournisseurs intégrés sont Météo-France AROME France HD et ICON EU via Open-Meteo, Infoclimat GFS et MET Norway (ECMWF HRES pour la France). Les connecteurs utilisent des unités harmonisées : températures en °C, vent en km/h et précipitations en mm. Les précipitations sont comparées selon leur période réelle de validité : cumul horaire précédent pour Open-Meteo, intervalle horaire suivant pour MET Norway et cumul sur 3 h écoulées pour Infoclimat. Les blocs de 3 h ne sont déclarés comparables que lorsque les données nécessaires sont disponibles. L'entrée **Fiabilité des modèles** archive temporairement sur le téléphone jusqu'à 42 exécutions (au plus une toutes les 6 heures), puis les confronte aux observations horaires Météo-France / data.gouv.fr (CSV horaires) de la station française la plus proche disponible (sans clé API). La comparaison utilise une fenêtre de publication différée de 4 jours et calcule l'erreur absolue moyenne et le biais pour la température, ainsi que l'erreur moyenne du vent. Les précipitations restent exclues du score tant que leurs périodes de mesure observées ne sont pas correctement alignées.

 Le problème d'installation directe depuis le gestionnaire de fichiers pourra être diagnostiqué séparément.

**Prochaines étapes :** tester sur téléphone l'accès Infoclimat avec une URL JSON personnelle, vérifier les variables et les échéances, intégrer Météo-France, puis terminer l'alignement strict des échéances entre fournisseurs et les tests automatisés.

## Documentation

- [Cahier des charges](docs/CAHIER_DES_CHARGES.md)
- [Architecture envisagée](docs/ARCHITECTURE.md)
- [Fournisseurs et conditions d'accès](docs/FOURNISSEURS.md)
- [Guide pas-à-pas pour créer les accès API gratuits](docs/GUIDE_CONFIGURATION_API.md)
- [Compilation automatique de l'APK et publication des Releases](docs/BUILD_ET_RELEASE.md)


## Fiabilité des modèles : conservation des données

La fiabilité est maintenant collectée par GitHub Actions et stockée dans le dépôt sous forme d'archives courtes et d'agrégats mensuels. L'application conserve localement les préférences et le cache météo.

Une première chaîne de collecte centralisée est préparée sur la branche `feature/android-foundation` :
- le workflow `.github/workflows/reliability-collection.yml` est prévu toutes les 6 heures (UTC), et peut être lancé manuellement ;
- la liste des villes est définie dans `config/reliability-cities.json` (maximum cinq ; Chaumont 52 est la ville de validation initiale) ;
- le collecteur Python récupère AROME France HD et ICON EU via Open-Meteo, ainsi que MET Norway / ECMWF, puis cherche les deux stations Météo-France les plus proches (80 km maximum) ;
- les observations sont comparées après un délai prudent de 96 h ; les scores température/vent sont agrégés par mois avec MAE, biais, RMSE et nombre d'échantillons ;
- les prévisions brutes sont conservées 14 jours ; les agrégats mensuels sont conservés sans limite de durée dans `data/reliability-aggregates.json` ;
- les téléchargements NOAA restent temporaires sur le runner ; aucune clé GitHub personnelle n'est nécessaire dans l'APK.

**Limites à ce stade :** Infoclimat n'est pas encore intégré à l'archive de fiabilité. Les deux stations proposées sont recherchées dans le CSV du département principal et des départements limitrophes configurés pour chaque ville. L'écran Paramètres permet de sélectionner les villes déjà présentes dans le référentiel central (cinq maximum), mais l'ajout d'une nouvelle ville au référentiel reste une modification de configuration du dépôt. Le planning GitHub sera actif après intégration du workflow dans la branche par défaut `main`.


## État de la version 0.14.0

- L'écran d'accueil comporte le logo comparatif, le choix de ville, l'actualisation et des accès directs au résumé, au détail horaire et à la fiabilité.
- Les paramètres permettent de choisir jusqu'à cinq villes déjà configurées dans le référentiel central.
- Les stations Météo-France des départements limitrophes configurés sont intégrées à la recherche des deux références les plus proches.
- Les deux stations candidates sont évaluées séparément ; le choix de station effectué dans l'application reste local à l'appareil.
- Les APK Debug et Release personnelles sont signées avec la même clé persistante de CI et conservent le même identifiant de paquet `.debug`. Cette distribution est destinée à l'installation directe, pas au Google Play Store. Une ancienne installation signée avec une autre clé peut nécessiter une désinstallation unique avant la première installation de cette chaîne stabilisée.
