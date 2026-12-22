# Météo Comparateur

Application Android native et gratuite qui compare les prévisions météo de plusieurs sources pour une ville choisie dans l'application. Le projet est conçu pour une installation directe sur téléphone, sans publication sur Google Play.

## Fonctionnalités

- Prévisions sur 24 heures avec quatre sources : Météo-France AROME HD via Open-Meteo, Météo Allemagne ICON EU via Open-Meteo, Infoclimat GFS et MET Norway / ECMWF.
- Résumé comparatif, graphique des températures et détail horaire par fournisseur.
- Recherche d'une commune, sélection manuelle ou localisation ponctuelle.
- Actualisation à l'ouverture et à la demande ; pas de suivi GPS permanent.
- Paramètres de fiabilité : choix de jusqu'à cinq villes parmi celles enregistrées dans le référentiel central et choix local de la station de référence parmi les deux candidates proposées.
- Écran de fiabilité alimenté par des observations horaires Météo-France et des prévisions archivées automatiquement par GitHub Actions.

## Fiabilité des prévisions

Le workflow `.github/workflows/reliability-collection.yml` fonctionne toutes les six heures (minute 17 UTC) et peut aussi être lancé manuellement.

Pour chaque ville active de `config/reliability-cities.json`, le collecteur :
1. récupère AROME HD, ICON EU et MET Norway / ECMWF ;
2. télécharge les CSV horaires Météo-France du département principal et des départements limitrophes déclarés dans `neighbor_departments` ;
3. recherche les deux stations les plus proches dans un rayon maximal de 80 km ;
4. calcule séparément les scores de chaque station, sans mélanger leurs observations ;
5. confronte les prévisions aux observations après 96 heures de recul ;
6. publie les agrégats mensuels (MAE, biais, RMSE et nombre d'échantillons).

Les CSV d'observation sont temporaires sur le runner GitHub. Les prévisions brutes sont conservées 14 jours ; les statistiques mensuelles compactes sont conservées dans `data/reliability-aggregates.json`. Le résumé utilisé par l'application est `data/reliability-summary.json`.

**Chaumont (52)** est la ville de validation actuelle. Le périmètre comprend le 52 et ses départements limitrophes déclarés : 10, 21, 51, 55, 70 et 88. La liste des villes disponibles dans l'application dépend de la configuration centrale : sélectionner une ville dans l'application ne l'ajoute pas au collecteur.

Les scores restent indicatifs tant qu'un historique suffisamment long et représentatif n'a pas été accumulé. Le seuil de classement actuel est de 24 échantillons par variable et par station. Les précipitations ne sont pas encore incluses dans le score de fiabilité, car leurs fenêtres de cumul doivent être harmonisées avec les observations.

## Compilation et installation

Le workflow `.github/workflows/build-apk.yml` compile les variantes Debug et Release personnelles, vérifie leurs certificats et leurs identifiants de paquet, puis publie les deux APK comme artefacts GitHub Actions.

La variante Release personnelle est signée avec la même clé persistante de CI que la variante Debug et conserve l'identifiant de paquet `fr.meteocomparateur.debug`. Cette signature est destinée à l'installation directe sur le téléphone, pas à une publication Google Play. Une ancienne installation signée avec une clé différente peut nécessiter une désinstallation unique avant la première installation de cette chaîne stabilisée ; les versions suivantes doivent conserver le même certificat.

Les versions publiées sont générées par `.github/workflows/release-apk.yml` à partir d'un tag `v*`.

## Structure utile

- `app/` : application Android Kotlin.
- `scripts/reliability_collector.py` : collecte et calcul des scores.
- `config/reliability-cities.json` : villes suivies et départements à examiner.
- `data/reliability-summary.json` : résumé public lu par l'application.
- `data/reliability-forecasts.json` : archive temporaire des prévisions.
- `data/reliability-aggregates.json` : agrégats mensuels compacts.
- `tests/` : tests unitaires du collecteur.

## Sécurité et limites

- Aucun jeton GitHub personnel n'est intégré à l'APK.
- Les données de localisation sont utilisées ponctuellement pour calculer la météo demandée.
- Les choix de ville et de station de fiabilité sont stockés localement sur le téléphone.
- L'ajout d'une ville au service central nécessite une modification de `config/reliability-cities.json`. Le bouton « Ajouter une ville de collecte » dans Paramètres prépare une demande GitHub avec les coordonnées de la commune ; la validation et l'ajout au collecteur restent une opération du dépôt.
- Infoclimat est utilisé pour les prévisions, mais pas encore pour les observations de fiabilité : l'accès Open Data impose des contraintes de jeton et d'adresse IP à valider pour GitHub Actions.
- Les sites Plein Champ et Météociel ne sont pas intégrés ; aucun scraping fragile n'est utilisé pour les scores.

## Documentation

- [Cahier des charges](docs/CAHIER_DES_CHARGES.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Fournisseurs et conditions d'accès](docs/FOURNISSEURS.md)
- [Guide de configuration](docs/GUIDE_CONFIGURATION_API.md)
- [Collecte de fiabilité](docs/COLLECTE_FIABILITE.md)
- [Audit des sources](docs/AUDIT_SOURCES_FIABILITE.md)
- [Compilation et Releases](docs/BUILD_ET_RELEASE.md)
- [Feuille de route complète](docs/ROADMAP.md)
