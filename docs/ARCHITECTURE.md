# Architecture actuelle

## Vue d'ensemble

Application Android native Kotlin, sans serveur applicatif personnel. Les prévisions destinées à l'écran principal sont récupérées directement auprès des fournisseurs. Une collecte indépendante GitHub Actions archive les prévisions de référence et les compare aux observations Météo-France pour construire des statistiques de fiabilité.

## Application Android

- `MainActivity.kt` : navigation, écrans Résumé, Détail horaire, Fiabilité, À propos, recherche de ville et localisation ponctuelle.
- `CitySearchClient.kt` : géocodage Open-Meteo pour les communes françaises.
- `OpenMeteoClient.kt` : prévisions AROME France HD et ICON EU, avec timestamps Unix/UTC et unités explicites.
- `InfoclimatClient.kt` : prévisions GFS Infoclimat et cumuls de précipitations sur trois heures.
- `MetNorwayClient.kt` : prévisions MET Norway, avec conversion des vitesses de vent.
- `ForecastHistoryStore.kt`, `ForecastVerification.kt` et `StationObservation.kt` : archive locale limitée, modèle de relevé et fonctions de comparaison avec des observations.

L'interface affiche les échéances en heure locale, mais les comparaisons reposent sur des instants UTC. Les données manquantes restent absentes et ne sont pas inventées.

## Mise à jour Android

Au lancement (au plus une fois par jour) et sur demande depuis À propos, l'application interroge la dernière Release GitHub, compare le numéro de version, télécharge l'APK avec DownloadManager puis lance l'installateur Android. Android peut demander une autorisation explicite d'installation pour cette application. La mise à jour conserve le même identifiant de paquet et le même certificat de signature.

## Collecte de fiabilité

Le workflow `.github/workflows/reliability-collection.yml` s'exécute toutes les six heures. Le collecteur :
- sélectionne une commune proche du centre géographique de chaque département métropolitain via geo.api.gouv.fr ;
- conserve les communes prioritaires définies dans `config/reliability-cities.json` ;
- télécharge une seule fois chaque CSV départemental nécessaire pendant une exécution et le réutilise ;
- récupère AROME HD, ICON EU et MET Norway ;
- compare les valeurs horaires aux observations Météo-France après 96 heures ;
- calcule température, vent et précipitations sur des fenêtres horaires complètes ;
- restaure les données depuis `reliability-data` avant chaque exécution, puis y republie les archives et le résumé ;
- conserve les prévisions brutes 7 jours et les agrégats mensuels au-delà.

Les deux stations les plus proches sont évaluées séparément. La première station candidate est utilisée par défaut dans la fiabilité générale. Les départements ultramarins sont exclus de ce premier réseau de référence métropolitain.

## Workflows GitHub Actions

- `build-apk.yml` : compilation Debug et Release, contrôle du certificat et publication d'artefacts.
- `release-apk.yml` : compilation et publication d'une Release à partir d'un tag `v*`.
- `reliability-collection.yml` : collecte et consolidation toutes les six heures.
- `nettoyage.yml` : entretien du dépôt.
- `signing-key-keepalive.yml` : maintien de la clé de signature persistante.

## Données locales et permissions

L'application demande Internet et l'accès ponctuel à la localisation approximative/précise. Elle ne demande pas de localisation en arrière-plan. Aucun secret fournisseur n'est requis ni stocké par l'application. Les préférences et la ville sélectionnée sont stockées dans SharedPreferences ; les archives de prévisions locales sont limitées en nombre d'exécutions. `allowBackup=false` est défini dans le manifeste.

L'autorisation `REQUEST_INSTALL_PACKAGES` sert uniquement à l'installation guidée des mises à jour APK depuis les Releases GitHub. Elle doit être confirmée par l'utilisateur dans les paramètres Android si le système l'exige.

## Points de validation

- Vérifier les permissions effectives et les données locales pendant l'audit de sécurité.
- Vérifier les dépendances Gradle et les actions GitHub référencées.
- Contrôler les erreurs réseau, valeurs nulles, unités et fuseaux sur plusieurs jours.
- Valider les parcours et les dimensions sur un appareil Android réel.
