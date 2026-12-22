# Audit technique — sécurité, stockage, dépendances et couverture

Date : 22 décembre 2026  
Périmètre : branche `main` (0.14.4) et branche de préparation 0.14.5. Audit statique du dépôt et du dernier résumé de collecte disponible ; il ne remplace pas un test sur téléphone ni un scan dynamique.

## 1. Couverture géographique et stations

Dernier résumé central examiné : `data/reliability-summary.json`, mis à jour le 22 décembre 2026 à 10:00 UTC.

- 96 communes de référence, une par département métropolitain, dont les deux départements corses.
- 94 communes disposent de deux stations Météo-France candidates ; 2 communes corses n'ont aucune station candidate.
- 188 stations candidates au total : 85 à 10 km ou moins, 102 entre 10 et 25 km, 1 entre 25 et 50 km, aucune au-delà de 50 km. Distance médiane : 10,2 km ; 90e percentile : 16,6 km ; maximum : 26,1 km.
- Les deux absences concernent Santa-Maria-Siché (2A) et Castineta (2B). Les CSV horaires 2A/2B ne sont pas présents dans le jeu de données principal actuellement utilisé ; le repli vers le département 06 ne trouve pas de station dans le rayon de 80 km. J'ai identifié un second jeu officiel Météo-France, « Données climatologiques de base - horaires - stations complémentaires » (311 fichiers), qui n'est pas encore interrogé par le collecteur. Il faut vérifier s'il contient des stations corses avant de conclure à une absence de données : [jeu de données complémentaire](https://www.data.gouv.fr/datasets/donnees-climatologiques-de-base-horaires-stations-complementaires).
- Chaumont : CHAUMONT-SEMOUTIERS à 7,2 km et BOURDONS_SAPC à 16,6 km.
- Dernière collecte : 7 erreurs AROME HD et 9 erreurs ICON EU signalées sur des communes ; cela reste à surveiller sur plusieurs exécutions, car il s'agit d'un instantané et non d'un taux de disponibilité stabilisé.

**Conclusion :** bonne couverture des stations sur le réseau métropolitain échantillonné, mais pas une couverture exhaustive de toutes les communes ni de tous les microclimats. La Corse doit être corrigée ou explicitement exclue avec un statut documenté. Les distances seules ne valident pas la représentativité climatique : altitude, exposition et environnement des stations restent à examiner.

## 2. Permissions et données Android

Permissions déclarées dans le manifeste :

- `INTERNET` : nécessaire aux fournisseurs météo, à la recherche de villes, à la géolocalisation inversée et aux Releases GitHub.
- `ACCESS_COARSE_LOCATION` et `ACCESS_FINE_LOCATION` : utilisées uniquement lorsque l'utilisateur demande « Ma position ». Aucun accès de localisation en arrière-plan n'est déclaré.
- `REQUEST_INSTALL_PACKAGES` : utilisé pour ouvrir l'installateur Android après téléchargement d'une mise à jour. Android conserve la confirmation explicite de l'utilisateur.

L'application enregistre les coordonnées de la ville sélectionnée dans des préférences privées. Lorsqu'une position actuelle est choisie, les coordonnées sont aussi transmises aux services météo pour calculer les prévisions. Les fournisseurs concernés sont Open-Meteo, Infoclimat et MET Norway ; la recherche de ville et le nom de commune utilisent également des services réseau. Il n'y a pas de serveur applicatif personnel.

Données locales repérées :

- Préférences de ville et paramètres de mise à jour dans `meteo_preferences`.
- Historique de prévisions dans `forecast_history`, limité à 42 collectes par ville (environ 10,5 jours à intervalle de 6 h).
- Caches séparés Open-Meteo (20 min), Infoclimat (1 h) et MET Norway (3 h).
- `android:allowBackup="false"` est défini dans le manifeste.

**Point à corriger :** les caches sont expirés lors de la lecture, mais les anciennes entrées correspondant aux villes précédemment consultées ne sont pas purgées explicitement. À terme, l'espace des préférences peut donc grossir si l'utilisateur change souvent de ville. Prévoir une purge bornée des entrées expirées.

**À confirmer :** vérifier sur l'appareil le choix Android « localisation approximative » et le comportement de la demande simultanée coarse/fine. La localisation précise peut être conservée si elle apporte un bénéfice réel, mais l'application ne doit pas la demander en permanence.

## 3. Secrets et sécurité applicative

- Aucun fichier local de secrets n'est requis pour les fournisseurs actuels ; `.gitignore` protège notamment `secrets.properties`, les fichiers `.env` et les clés de signature.
- Les préférences Android sont privées à l'application et la sauvegarde Android est désactivée.
- L'application accepte uniquement les URLs HTTPS pour le téléchargement de l'APK depuis la Release GitHub. Le manifeste désactive maintenant explicitement le trafic HTTP en clair avec `android:usesCleartextTraffic="false"`.
- Le code Infoclimat contient actuellement des paramètres `_auth` et `_c` intégrés à l'URL de requête. Ils sont volontairement omis de ce rapport. Leur statut doit être confirmé auprès d'Infoclimat : s'il s'agit d'identifiants personnels ou révocables, ils doivent être renouvelés et ne doivent pas être considérés comme secrets sûrs dans une APK distribuée (un jeton embarqué dans une application peut être extrait).
- Le certificat de signature Android est conservé dans le cache GitHub Actions. Il ne faut ni le supprimer ni le remplacer, car les mises à jour installées en dépendent.

### Correction de workflow préparée

Le workflow de compilation des Pull Requests restaurait le cache contenant la clé de signature persistante. Un code soumis dans une PR pouvait donc potentiellement lire cette clé. La branche d'audit modifie le workflow pour :
- ne plus restaurer la clé persistante lors d'un événement `pull_request` ;
- générer une clé temporaire réservée aux builds de PR ;
- rendre le cache Gradle en lecture seule pour les PR.

Les APK produits dans une PR ne seront donc pas adaptés à la mise à jour d'une installation existante. Les builds de confiance sur les branches du dépôt et les Releases conservent la clé stable.

## 4. Dépendances

Versions observées :

- Android Gradle Plugin : 8.7.3
- Kotlin Android : 2.0.21
- Gradle utilisé par Actions : 8.9
- Java : 17
- Android compile/target SDK : 35 ; min SDK : 26

Aucune dépendance externe d'exécution n'est déclarée dans le module Android : l'application utilise les API Android et `org.json`. Le collecteur Python et ses tests utilisent la bibliothèque standard ; aucun `requirements.txt` n'est présent.

**Alerte à vérifier :** un inventaire tiers de l'AGP 8.7.3 remonte des vulnérabilités dans certaines dépendances transitives de l'outil de build, notamment Bouncy Castle 1.77 (CVE-2026-8763, corrigé en 1.85) et Netty 4.1.93 (CVE-2026-75595, corrigé en 4.1.137). Ces composants sont associés à la chaîne de compilation, pas déclarés comme dépendances d'exécution de l'application ; cela ne prouve donc pas que l'APK est vulnérable. Il faut confirmer les versions réellement résolues par Gradle et leur usage avant de décider du correctif. Sources : [inventaire AGP 8.7.3](https://mvnrepository.com/artifact/com.android.tools.build/gradle/8.7.3), [avis Bouncy Castle](https://github.com/advisories/GHSA-9pwp-9qqc-pr26), [avis Netty](https://github.com/advisories/GHSA-c4c3-7fpv-j4q5).

La branche AGP 9.5 est disponible, mais sa documentation demande Gradle 9.6.0 : ce serait une migration de la chaîne de build, à faire dans une PR distincte avec compilation complète, pas en même temps que la publication 0.14.5. Voir les [notes officielles AGP 9.5](https://developer.android.com/build/releases/agp-9-5-0-release-notes).

Un fichier `.github/dependabot.yml` est ajouté dans cette branche pour demander des propositions hebdomadaires de mise à jour Gradle et GitHub Actions. Cela automatise les mises à jour de versions, mais ne remplace pas un rapport de vulnérabilités/SBOM.

**Limite de l'audit :** les versions ont été relevées, mais aucun rapport automatisé de dépendances réellement résolues/SBOM n'est encore produit. Il faut donc confirmer les versions transitives avec un scan dédié avant stabilisation.

## 5. Workflows GitHub Actions

- Le workflow Android de compilation utilise `permissions: contents: read`.
- Les workflows de publication utilisent `contents: write`, nécessaire pour créer une Release.
- La collecte planifiée utilise `contents: write` pour publier les archives et statistiques ; elle s'exécute toutes les six heures et ne se déclenche pas sur `pull_request`.
- Le nettoyage des anciens runs utilise `actions: write` et `contents: read`.
- Les actions tierces sont référencées par tags de version (`@vN`) et non par SHA complet. Un épinglage par SHA avec mise à jour contrôlée renforcerait la protection contre un changement malveillant de tag.
- Le workflow de nettoyage conserve au minimum deux exécutions par workflow.

## 6. Actions restantes

1. Tester la correction du cache de signature sur une PR et vérifier que les builds de confiance conservent le certificat habituel ; le manifeste interdit explicitement le trafic HTTP en clair.
2. Vérifier le jeu horaire des stations complémentaires Météo-France pour 2A/2B ; l'intégrer si des observations pertinentes y sont disponibles, sinon documenter une exclusion explicite.
3. Purger les anciennes entrées des caches météo locaux.
4. Confirmer le statut des paramètres Infoclimat `_auth` / `_c` avec le fournisseur.
5. Générer l'arbre réel des dépendances Gradle, confirmer les alertes transitoires AGP et planifier une mise à niveau testée ; envisager l'épinglage des actions par SHA.
6. Contrôler plusieurs collectes successives, puis la qualité climatologique des stations candidates.
7. Vérifier sur le téléphone les permissions de localisation et le parcours d'installation APK.

