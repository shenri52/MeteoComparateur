# Audit technique — sécurité, stockage, dépendances et couverture

Date : 22 décembre 2026  
Périmètre : branche `main` après fusion des PR #15 à #18 (code préparé en 0.14.7, version publiée toujours 0.14.6). Audit statique du dépôt, des workflows et du rapport Gradle produit par la CI ; il ne remplace pas un test sur téléphone ni un scan dynamique complet.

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
- `ACCESS_COARSE_LOCATION` : seule permission de localisation déclarée ; utilisée uniquement lorsque l'utilisateur demande « Ma position ». `ACCESS_FINE_LOCATION` a été retirée. Aucun accès de localisation en arrière-plan n'est déclaré.
- `REQUEST_INSTALL_PACKAGES` : utilisé pour ouvrir l'installateur Android après téléchargement d'une mise à jour. Android conserve la confirmation explicite de l'utilisateur.

L'application enregistre les coordonnées de la ville sélectionnée dans des préférences privées. Lorsqu'une position actuelle est choisie, les coordonnées sont aussi transmises aux services météo pour calculer les prévisions. Les fournisseurs concernés sont Open-Meteo, Infoclimat et MET Norway ; la recherche de ville et le nom de commune utilisent également des services réseau. Il n'y a pas de serveur applicatif personnel.

Données locales repérées :

- Préférences de ville et paramètres de mise à jour dans `meteo_preferences`.
- Historique de prévisions dans `forecast_history`, limité à 42 collectes par ville (environ 10,5 jours à intervalle de 6 h).
- Caches séparés Open-Meteo (20 min), Infoclimat (1 h) et MET Norway (3 h).
- `android:allowBackup="false"` est défini dans le manifeste.
- Une purge automatique est maintenant ajoutée dans `WeatherCachePruner.kt` : à chaque lecture de cache, les entrées expirées/orphelines sont supprimées et le nombre de lieux conservés est plafonné (24 clés Open-Meteo pour les modèles, 12 Infoclimat et 12 MET Norway). Les caches récents sont conservés ; l'historique de fiabilité reste séparé.

**À confirmer :** vérifier sur l'appareil le parcours Android de localisation approximative et le comportement de « Ma position » avec `ACCESS_COARSE_LOCATION` seule.

## 3. Secrets et sécurité applicative

- Aucun fichier local de secrets n'est requis pour les fournisseurs actuels ; `.gitignore` protège notamment `secrets.properties`, les fichiers `.env` et les clés de signature.
- Les préférences Android sont privées à l'application et la sauvegarde Android est désactivée.
- L'application accepte uniquement les URLs HTTPS pour le téléchargement de l'APK depuis la Release GitHub. Le manifeste désactive maintenant explicitement le trafic HTTP en clair avec `android:usesCleartextTraffic="false"`.
- Le client Infoclimat utilise les paramètres `_auth` et `_c` issus du lien public de l'API GFS. Ils ne sont pas des identifiants de connexion au téléphone ni des permissions Android. Comme tout paramètre embarqué dans une APK, ils sont extractibles et peuvent être réutilisés pour appeler l'API ; le risque éventuel concerne l'usage/quota du service Infoclimat, pas l'accès au téléphone. Ils sont conservés pour ne pas casser le fournisseur.
- Le certificat de signature Android actuel est conservé dans le cache GitHub Actions. Il ne faut ni le supprimer ni le remplacer, car les mises à jour installées en dépendent. La migration vers un keystore dédié dans les Secrets GitHub n'est pas encore réalisée ; aucun APK 0.14.7 n'est publié.

### Correction de workflow préparée

Le workflow de compilation des Pull Requests restaurait le cache contenant la clé de signature persistante. Un code soumis dans une PR pouvait donc potentiellement lire cette clé. La branche d'audit modifie le workflow pour :
- ne plus restaurer la clé persistante lors d'un événement `pull_request` ;
- générer une clé temporaire réservée aux builds de PR ;
- rendre le cache Gradle en lecture seule pour les PR.

Les APK produits dans une PR ne seront donc pas adaptés à la mise à jour d'une installation existante. Les builds de confiance sur les branches du dépôt et les Releases conservent la clé stable.

## 4. Dépendances

Versions actuelles :
- Android Gradle Plugin : 8.13.2
- Kotlin Android : 2.0.21
- Gradle utilisé par Actions : 8.13
- Java : 17
- Android compile/target SDK : 35 ; min SDK : 26

Aucune dépendance externe d'exécution n'est déclarée dans le module Android : l'application utilise les API Android et `org.json`. Le collecteur Python et ses tests utilisent la bibliothèque standard ; aucun `requirements.txt` n'est présent.

**Dépendances transitives de l'outil de build :** l'inventaire public de l'AGP 8.7.3 signale notamment Bouncy Castle 1.77 et Netty 4.1.93.Final, ainsi que Guava 31.1-jre et protobuf-java 3.22.3 dans certains chemins de dépendances. Les avis associés concernent des bibliothèques de la chaîne de compilation, pas les bibliothèques embarquées dans l'APK. Cela ne constitue donc pas une preuve d'exécution de code sur le téléphone. Sources : [inventaire AGP 8.7.3](https://mvnrepository.com/artifact/com.android.tools.build/gradle/8.7.3), [avis Bouncy Castle](https://github.com/advisories/GHSA-wg6q-6289-32hp), [avis Netty](https://github.com/advisories/GHSA-c4c3-7fpv-j4q5).

### Mise à niveau et contrôle actuellement intégrés

- Android Gradle Plugin porté de 8.7.3 à 8.13.2.
- Gradle des workflows porté de 8.9 à 8.13, version minimale requise par AGP 8.13.
- Kotlin 2.0.21, Java 17 et SDK Android 35 conservés pour limiter le périmètre du changement.
- Le workflow génère les rapports `debugRuntimeClasspath` et `buildEnvironment`, les publie en artefact et exécute `scripts/check_gradle_dependency_report.py`.
- Résultat vérifié dans l'artefact CI du 22 décembre 2026 : le classpath d'exécution de l'application ne contient que Kotlin stdlib 2.0.21 et les annotations JetBrains 13.0 ; aucune des bibliothèques signalées ci-dessous n'est embarquée dans le runtime Android.
- Le classpath de compilation contient toutefois encore des versions transitives vulnérables dans l'environnement de build : Bouncy Castle 1.79 (CVE-2026-8763, corrigé en 1.85), Netty 4.1.110.Final (plusieurs avis 2026, dont des corrections à partir de 4.1.136/4.1.137 selon l'avis) et Guava 33.3.1-jre (CVE-2026-102554, corrigé à partir de 33.7.2-android). Protobuf 3.25.5 est au niveau corrigé pour CVE-2024-7254.
- Le projet force désormais les versions corrigées sur le classpath de build dans `build.gradle.kts` : Bouncy Castle 1.85, Netty 4.1.137.Final, Guava 33.7.2-jre et protobuf-java 3.25.5. Le garde-fou `scripts/check_gradle_dependency_report.py` vérifie les versions résolues, et non seulement les versions demandées. Le rapport CI du run 51065981035 confirme les versions résolues ci-dessus ; l'étape de contrôle des dépendances a réussi. Le runtime Android reste limité à Kotlin stdlib 2.0.21 et JetBrains annotations 13.0. Il s'agit d'un contrôle ciblé, pas d'un audit SCA exhaustif.
- Dependabot est activé pour proposer chaque semaine des mises à jour Gradle et GitHub Actions.

Compatibilité officielle : AGP 8.13 requiert Gradle 8.13 ; Java 17 est compatible. Voir [la matrice officielle AGP/Gradle](https://developer.android.com/build/releases/about-agp).


## 5. Workflows GitHub Actions

- Le workflow Android de compilation utilise `permissions: contents: read`.
- Les workflows de publication utilisent `contents: write`, nécessaire pour créer une Release.
- La collecte planifiée utilise `contents: write` pour publier les archives et statistiques ; elle s'exécute toutes les six heures et ne se déclenche pas sur `pull_request`.
- Le nettoyage des anciens runs utilise `actions: write` et `contents: read`.
- Toutes les actions GitHub encore utilisées sont épinglées sur des SHA complets. Les anciens workflows de publication 0.14.2, 0.14.4, 0.14.5 et 0.14.6 ont été retirés du répertoire exécutable par la PR #18 ; le workflow générique `release-apk.yml` reste actif.
- Le workflow de nettoyage conserve au minimum deux exécutions par workflow.

## 6. Actions restantes

1. Tester la correction du cache de signature sur une PR et vérifier que les builds de confiance conservent le certificat habituel ; le manifeste interdit explicitement le trafic HTTP en clair et l'URL de mise à jour est limitée aux Releases officielles.
2. Vérifier le jeu horaire des stations complémentaires Météo-France pour 2A/2B ; l'intégrer si des observations pertinentes y sont disponibles, sinon documenter une exclusion explicite.
3. Tester la purge des caches sur l'appareil après plusieurs changements de ville.
4. Corriger le garde-fou de dépendances : il manque actuellement les seuils Bouncy Castle < 1.85, Netty < 4.1.136/4.1.137 et Guava < 33.7.2-android ; mettre à niveau ou isoler les dépendances de build, puis revalider la compilation.
5. Continuer à surveiller les mises à jour des actions épinglées par SHA via Dependabot.
6. Contrôler plusieurs collectes successives, puis la qualité climatologique des stations candidates.
7. Vérifier sur le téléphone les permissions de localisation et le parcours d'installation APK.



## État vérifié après les PR #15 à #18 — 22 décembre 2026

- Le manifeste actuel ne déclare que `INTERNET`, `REQUEST_INSTALL_PACKAGES` et `ACCESS_COARSE_LOCATION`. Le trafic HTTP en clair est désactivé et la sauvegarde Android est désactivée.
- `WeatherCachePruner` est appelé par les trois clients météo. Il supprime les entrées expirées, les données sans horodatage valide et les horodatages orphelins ; il limite les caches à 24 clés Open-Meteo, 12 Infoclimat et 12 MET Norway. La purge intervient lors des lectures de cache, pas immédiatement au changement de ville ; le test sur téléphone après plusieurs changements de ville reste à faire. L'historique `forecast_history` est séparé et n'est pas purgé par ce composant.
- Le contrôle de mise à jour intégré vérifie d'abord le SHA-256 du fichier téléchargé à partir du champ `digest` de l'asset GitHub Release, puis l'identifiant du paquet et le certificat Android attendu. Si le digest manque ou n'est pas valide, l'installation est refusée. La validation sur téléphone reste à faire.
- La protection GitHub de `main` et des tags `v*` est active. La règle `main` exige une Pull Request, bloque les suppressions et les force-push ; aucun approbateur n'est exigé pour permettre le fonctionnement en solo. Les tags `v*` ne peuvent être ni modifiés ni supprimés, mais leur création reste autorisée.
- Les Actions GitHub encore présentes utilisent des références SHA complètes. Les anciens workflows de publication versionnés ont été supprimés ; les anciennes Releases ne sont pas affectées.
- La recherche de quelques signatures courantes de secrets dans le code indexé n'a retourné aucun résultat. Cette vérification limitée ne remplace pas un véritable secret scanning de l'ensemble de l'historique Git.
- Le résumé de fiabilité #46 contient 96 communes. Chaumont possède deux stations candidates (52469001 à 7,2 km et 52061002 à 16,6 km), avec 377 observations chargées chacune. Aucun score général ou mensuel n'est encore calculé ; respecter le délai de 96 h et le seuil de 24 échantillons.

### Points toujours bloquants ou à tester

1. Préparer la migration vers une clé de signature dédiée, stockée dans les Secrets GitHub et sauvegardée hors ligne. Ne jamais remplacer la clé actuelle avant validation du plan de transition ; la migration nécessitera une réinstallation unique.
2. Tester sur le HONOR la mise à jour, la vérification SHA-256/certificat, le nettoyage des APK et la localisation approximative.
3. Vérifier les CSV horaires complémentaires Météo-France pour les stations corses 2A/2B.
4. Continuer à surveiller les collectes, la qualité des observations et les premiers scores de fiabilité.
5. Effectuer un secret scanning complet du dépôt et de l'historique Git si l'outil GitHub approprié est disponible.
