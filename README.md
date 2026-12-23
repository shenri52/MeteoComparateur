# Météo Comparateur

Application Android native et gratuite qui compare les prévisions météo de plusieurs modèles pour une ville choisie. Distribution directe par APK ; le projet n'est pas destiné au Google Play Store.

## Application Android

- Prévisions sur 24 heures avec cinq modèles : Météo-France AROME HD via Open-Meteo, ICON (DWD) via Open-Meteo, Infoclimat GFS, MET Norway et UKMO Global via Open-Meteo.
- Résumé comparatif, graphique des températures et détail horaire par fournisseur, avec l'heure de dernière actualisation des données en cache pour chaque source.
- Recherche de commune, sélection par toucher et localisation ponctuelle.
- Actualisation à l'ouverture, à la reprise et par action manuelle ; aucun suivi GPS permanent.
- Écran Fiabilité intégré à la navigation, alimenté par les archives centralisées, avec résultats du point de référence le plus proche et synthèse nationale ; scores de pluie événementielle séparés entre 0–6 h et 6–24 h.
- Vérification automatique des nouvelles versions au lancement (au plus une fois par semaine), avec contrôle manuel depuis À propos ; téléchargement de l'APK et installation guidée par Android.

## Collecte et fiabilité

Le workflow `.github/workflows/reliability-collection.yml` fonctionne toutes les six heures (minute 17 UTC), indépendamment de l'ouverture de l'application.

À chaque exécution, le collecteur :
1. obtient les communes françaises et sélectionne une commune proche du centre géographique de chaque département métropolitain ;
2. conserve Chaumont, Laon et Notre-Dame-de-Monts comme points de référence prioritaires dans leurs départements ;
3. recherche les deux stations Météo-France les plus proches dans un rayon de 80 km, en examinant aussi les départements proches ; si le CSV du département principal est absent et qu'aucune station voisine n'est assez proche, la commune reste dans le résumé avec un statut explicite sans score d'observation ;
4. récupère AROME HD, ICON EU et MET Norway pour chaque commune ;
5. compare les prévisions aux observations horaires Météo-France après un délai de 96 heures ;
6. calcule MAE, biais et RMSE pour la température, le vent et les cumuls de pluie lorsque les observations et fenêtres horaires sont complètes ; calcule aussi un CSI de pluie événementielle (seuil 0,1 mm/h), en excluant les heures sèches correctes et en séparant les échéances 0–6 h et 6–24 h.

Les fichiers CSV départementaux sont téléchargés au plus une fois par département et par exécution, puis réutilisés pour les communes qui en ont besoin. Les fichiers téléchargés restent temporaires sur le runner GitHub. Les prévisions brutes sont conservées 7 jours ; les agrégats mensuels compacts sont conservés dans `data/reliability-aggregates.json`. Le résumé public lu par l'application est `data/reliability-summary.json`.

Les scores ne sont pas un classement fiable tant qu'ils ne disposent pas d'un échantillon suffisant et de plusieurs semaines de recul. Le seuil minimal actuel est de 24 observations valides par indicateur et par station.

## Conditions d'utilisation des sources météo

L'application personnelle est gratuite et sans publicité. Open-Meteo (AROME, ICON et UKMO) est soumis aux conditions de son API gratuite non commerciale ; AROME et ICON sont sous CC BY 4.0, tandis que UKMO est sous CC BY-SA 4.0 avec obligation de partage à l'identique pour les données et adaptations redistribuées. Infoclimat impose un usage non commercial et des limites de fréquence. MET Norway impose attribution, identification du client et respect du cache. Les observations Météo-France de fiabilité sont sous Licence Ouverte 2.0. Les attributions et liens de licence sont présentés dans À propos. Voir [le détail des conditions et attributions](docs/FOURNISSEURS.md).

## Compilation et installation

Le workflow `.github/workflows/build-apk.yml` compile les variantes Debug et Release personnelles et vérifie leur identifiant de paquet et leur certificat de signature. Le nom du fichier APK reste identique entre les versions : `MeteoComparateur.apk`. Le numéro de version est porté par l'application et le tag de Release.

La Release personnelle utilise l'identifiant Android `fr.meteocomparateur.debug` et la clé persistante de CI (empreinte SHA-256 : `9c7db8b25984308c3b50898a3ac51d3aa4cacff375f9801b26890a52172c1757`). Ne jamais supprimer ou remplacer cette clé : Android refuserait les mises à jour des APK déjà installées.

Les publications sont préparées directement par GitHub Actions : vérification de la version, compilation Release, contrôle du certificat, SHA-256 et création de la Release avec le nom fixe `MeteoComparateur.apk`. Les mises à jour intégrées utilisent la dernière Release GitHub et nécessitent l'autorisation Android d'installer des applications provenant de cette source.

## Structure du dépôt

- `app/` : application Android Kotlin.
- `scripts/reliability_collector.py` : sélection des communes, collecte et calcul des scores.
- `config/reliability-cities.json` : communes prioritaires et paramètres de couverture automatique.
- La branche dédiée `reliability-data` contient `data/reliability-summary.json` (résumé public), `data/reliability-forecasts.json.gz` (prévisions brutes compressées, conservées sept jours) et `data/reliability-aggregates.json` (agrégats mensuels compacts). Ces fichiers ne sont pas dupliqués dans `main`.
- `tests/` : tests unitaires du collecteur.

## Données et sécurité

- Aucun jeton GitHub personnel n'est intégré à l'APK.
- La localisation Android est utilisée ponctuellement, uniquement à la demande ; aucune géolocalisation continue.
- La ville choisie et les préférences d'affichage sont conservées localement.
- Les CSV Météo-France sont traités temporairement par GitHub Actions ; ils ne sont pas commités.
- Les réponses HTTP sont lues avec des limites de taille ; l'APK de mise à jour est vérifié puis installé depuis une copie privée.
- Les secrets de signature ne sont transmis qu'aux étapes shell qui en ont besoin.
- La politique de signalement des vulnérabilités est décrite dans [SECURITY.md](SECURITY.md).
- Infoclimat est utilisé pour les prévisions. Ses observations ne sont pas utilisées dans le calcul de fiabilité.

## Documentation

- [Cahier des charges](docs/CAHIER_DES_CHARGES.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Fournisseurs et conditions d'accès](docs/FOURNISSEURS.md)
- [Guide de configuration](docs/GUIDE_CONFIGURATION_API.md)
- [Collecte de fiabilité](docs/COLLECTE_FIABILITE.md)
- [Audit des sources](docs/AUDIT_SOURCES_FIABILITE.md)
- [Compilation et Releases](docs/BUILD_ET_RELEASE.md)
- [Feuille de route](docs/ROADMAP.md)
- [Politique de sécurité](SECURITY.md)

## Licence du code source

Le dépôt ne contient volontairement aucun fichier `LICENSE`. Le code est protégé par le droit d'auteur : aucune licence générale n'autorise sa réutilisation, sa modification ou sa redistribution hors des droits prévus par la loi. Nuance liée au dépôt public : les conditions de GitHub autorisent les autres utilisateurs à consulter et à forker le dépôt sur GitHub ; cela ne constitue pas une licence générale pour reprendre le code dans un autre projet ou le redistribuer ailleurs. Les licences des données météo et des bibliothèques tierces restent indépendantes et doivent être respectées pour les éléments concernés.
