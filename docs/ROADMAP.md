# Feuille de route — Météo Comparateur

Mise à jour : 22 décembre 2026. La version 0.14.6 est publiée (APK signé et vérifié). La préparation 0.14.7 est fusionnée dans main, mais aucun APK 0.14.7 n'est publié : la nouvelle clé RSA 4096 a été créée et les quatre secrets GitHub ont été configurés ; la migration technique est fusionnée dans `main` ; le contrôle de compilation avec les secrets GitHub reste à exécuter avant la transition téléphone. Les règles GitHub de protection de main et des tags v* sont désormais actives. La collecte nationale #46 a réussi : 96 communes, résumé actualisé à 12:00 UTC.

## Confirmé sur la version 0.14.2

- [x] La mise à jour Android de 0.13.1 vers 0.14.2 a fonctionné sans désinstallation (confirmation utilisateur).
- [x] Collecte de Chaumont, Laon et Notre-Dame-de-Monts terminée avec succès, run GitHub Actions 51003047443.
- [x] Les trois villes disposent de deux stations Météo-France candidates dans le résumé central.
- [x] Version 0.14.2 compilée Debug et Release ; identifiant de paquet et certificat contrôlés.
- [x] Release GitHub v0.14.2 créée depuis le commit source exact. Le versionName Gradle était bien 0.14.2 ; le libellé affiché dans l'application était resté codé en dur à 0.14.1. Le libellé doit devenir dynamique dans la prochaine version.
- [x] Corrections UTC, unités explicites, fenêtres de pluie, graphique, écran À propos et ergonomie intégrées dans 0.14.2.
- [x] Clé de signature persistante maintenue par GitHub Actions.

## Version 0.14.3 — développements et test téléphone

- [x] Graphique : remplacer les quatre lignes de valeurs min/max par deux repères globaux par tranche de six heures (maximum et minimum parmi les quatre modèles), placés au-dessus et au-dessous de leur courbe respective.
- [x] Pluie annoncée : séparer le titre et le sous-titre « Tranches communes de 3 h », élargir les barres et équilibrer les espacements avec les heures et les compteurs.
- [x] Retirer Paramètres et la sélection locale de villes/stations devenue inutile avec la collecte automatique.
- [x] Afficher Fiabilité comme un écran de navigation, et non une fenêtre modale ; supprimer la liste des stations et le texte obsolète sur deux stations à choisir.
- [x] Ajouter une loupe visible avant l'emoji de localisation pour rendre la recherche de ville évidente.
- [x] Première collecte nationale réalisée sur trois communes par département : 318 communes, 109 fichiers départementaux, 322 exécutions archivées. Le run #42 a réussi en 34 min 14 s. Les erreurs de prévision observées (délais réseau et HTTP 400 outre-mer) motivent le passage à un point métropolitain par département.
- [x] Réutiliser le catalogue des ressources et chaque CSV départemental téléchargé au cours d'une même exécution.
- [x] Ajouter les précipitations à l'archive et au score de fiabilité, avec comparaison uniquement des fenêtres horaires complètes d'une heure et contrôle qualité Météo-France.
- [x] Ajouter la vérification des Releases GitHub, le téléchargement par DownloadManager et le lancement guidé de l'installateur Android.
- [x] Actualiser le README, le cahier des charges et les documents d'architecture, collecte et publication pour supprimer les consignes obsolètes.
- [x] Syntaxe et tests Python validés par le workflow Android sur le commit applicatif courant (y compris les deux scénarios de département corse absent).
- [x] Compilation Android Debug et Release 0.14.4 réussie sur le commit applicatif 8f09f02 ; tests Python intégrés également réussis.
- [x] Collecte nationale #42 terminée avec succès : 318 communes, 109 CSV départementaux et 322 exécutions conservées. Les observations Météo-France ont été récupérées pour la très grande majorité des points. Des appels AROME/ICON ont échoué par timeout réseau et les appels outre-mer ont répondu HTTP 400 ; ces territoires sont donc exclus du prochain réseau métropolitain. Durée totale : 34 min 14 s.
- [x] Vérifier le résultat de la collecte réduite sur main : 96 communes de référence, 188 stations candidates ; 94 communes avec deux stations, 2 communes corses sans station candidate. 94 communes ont des observations chargées. Le résumé du 22/12/2026 à 10:00 UTC signale 7 erreurs AROME et 9 erreurs ICON sur des communes ; à suivre sur plusieurs runs.
- [ ] Optimiser ultérieurement le traitement des CSV d'observation : le run #42 montrait environ 25 minutes consacrées au téléchargement/traitement des fichiers, contre 8 min 47 s pour les appels de prévision.
- [ ] Vérifier que les stations prioritaires historiques ne sont pas dupliquées parmi les communes sélectionnées automatiquement.
- [ ] Valider les scores de pluie sur les observations réelles ; confirmer les unités et la convention temporelle RR du CSV Météo-France.
- [x] Tester sur le HONOR sous Android 13 les écrans et parcours de la version 0.14.3 (confirmation utilisateur).
- [x] Mise à jour intégrée 0.14.3 vers 0.14.4 testée avec succès sur le téléphone (confirmation utilisateur).
- [x] Les trois ajustements d'interface demandés sont intégrés dans la branche 0.14.4 ; contrôle visuel final à faire après installation de l'APK.

## Publication

- [x] Créer la Release GitHub `v0.14.2` à partir du commit exact de la version 0.14.2, avec son APK Release et son SHA-256. L'APK distribué devra toutefois être revérifié après le signalement de version 0.14.1.
- [x] Fusionner la branche 0.14.4 dans main (commit 143182a).
- [x] Release GitHub `v0.14.3` publiée depuis le commit applicatif testé `9c8307c`, avec `MeteoComparateur.apk` et `SHA256SUMS.txt`.
- [x] Release GitHub `v0.14.4` publiée automatiquement (run Actions 51031781803) : [APK direct](https://github.com/shenri52/MeteoComparateur/releases/download/v0.14.4/MeteoComparateur.apk) et [page de Release](https://github.com/shenri52/MeteoComparateur/releases/tag/v0.14.4).

## Version 0.14.4 publiée — ajustements d'interface

- [x] Graphique : retirer les valeurs numériques min/max de l'axe vertical tout en conservant les lignes de repère et les graduations horaires de 6 h.
- [x] Graphique : réduire l'espace vertical entre le graphique et sa légende.
- [x] Précipitations : rééquilibrer les marges du tableau pour le centrer dans sa carte.
- [x] Afficher le numéro de version réel depuis les métadonnées Android, et non depuis un texte codé en dur.
- [x] Valider les tests Python, les compilations Debug/Release et la publication de la version 0.14.4 (runs Actions 51030690050, 51030680957 et 51031781803).
- [x] Tester sur le HONOR la mise à jour intégrée depuis la 0.14.3 vers la 0.14.4 ; succès confirmé par l'utilisateur.

## Contrôles de qualité sur plusieurs jours

- [ ] Contrôler les horaires, unités et valeurs manquantes sur plusieurs jours pour les quatre fournisseurs.
- [ ] Vérifier les erreurs HTTP, les trous de série et la stabilité des caches.
- [ ] Vérifier les scores température, vent et précipitations, les échantillons, le MAE, le biais et le RMSE.
- [ ] Surveiller plusieurs semaines pour confirmer que les communes et stations donnent une couverture géographique représentative.
- [ ] Contrôler la taille des archives et le comportement de la rétention de 14 jours et des agrégats mensuels.

## Audit de sécurité et finition

- [x] Réaliser un premier audit statique des permissions, du stockage local, des dépendances, des workflows et de la couverture des stations ; rapport dans `docs/AUDIT_TECHNIQUE_2026-12.md`.
- [x] Isoler la clé de signature persistante : les Pull Requests utilisent une clé temporaire et un cache Gradle en lecture seule. La compilation de validation finale reste à réussir avant fusion.
- [ ] Résoudre l'absence de stations horaires pour les deux communes corses (2A/2B) ou documenter une exclusion explicite.
- [x] Ajouter une purge des caches météo expirés/orphelins et plafonner le nombre de lieux conservés (Open-Meteo 24 clés, Infoclimat 12, MET Norway 12). Test de compilation à valider en CI.
- [x] Confirmer que les paramètres `_auth` et `_c` Infoclimat font partie du lien public utilisé, et non d'identifiants personnels ; ils sont conservés.
- [ ] Réaliser une analyse de sécurité complète du dépôt et rechercher les secrets ou données sensibles accidentellement versionnés.
- [x] Retirer les permissions de localisation fine et ne conserver que `ACCESS_COARSE_LOCATION` ; l'application ne demande pas de localisation en arrière-plan.
- [ ] Tester sur le HONOR le parcours de localisation approximative et l'autorisation Android d'installation des mises à jour.
- [ ] Vérifier les données conservées localement, leur durée de conservation et l'absence de sauvegarde Android non souhaitée.
- [x] Porter AGP à 8.13.2 et Gradle CI à 8.13 ; ajouter les rapports de dépendances Gradle et un garde-fou CI pour les versions vulnérables ciblées. Compilation et rapports à valider en CI.
- [x] Restreindre l'accès au cache de signature aux builds de confiance ; les PR utilisent une clé jetable. Vérifier la réussite de la CI et poursuivre l'audit des actions tierces/épinglage SHA.
- [x] Examiner puis supprimer le client Android NOAA, le collecteur NOAA Python et le stockage chiffré de secrets inutilisés. Aucun appel de l'application ne les référençait. Supprimer également le modèle `secrets.properties.example` obsolète ; conserver les règles `.gitignore` de protection et le secret CI de signature Android.
- [x] Mettre à jour le README et les documents techniques pour la version 0.14.4.
- [ ] Effectuer une validation générale avant de considérer la version comme définitive.

## Points de vigilance

- Une commune proche du centroïde est choisie automatiquement dans chaque département métropolitain, sauf pour les points prioritaires configurés. Ce réseau d'environ 96 points est un échantillon statistique de référence, pas une mesure exhaustive des microclimats.
- Les stations les plus proches sont évaluées séparément ; le résumé général utilise la première candidate par défaut. La qualité climatologique (altitude, exposition, environnement) doit encore être vérifiée.
- Un score n'est affiché que si le seuil d'échantillons est atteint. Une collecte réussie ne signifie pas automatiquement qu'un classement est statistiquement fiable.
- Les cumuls de pluie de trois heures d'Infoclimat ne doivent jamais être mélangés avec des observations horaires sans harmonisation préalable.
- La clé persistante de signature ne doit jamais être supprimée ou remplacée après distribution.
- L'installation et la mise à jour intégrées restent soumises à l'autorisation Android explicite d'installer des applications provenant de cette source.


## Version 0.14.5 — correctifs demandés

- [x] Rétablir l’axe Y vertical du graphique, ses petites graduations et les valeurs de pas ; ne plus afficher les min/max au milieu des courbes.
- [x] Passer la vérification automatique des mises à jour à une fois par semaine ; ne mémoriser le contrôle que si la réponse GitHub est exploitable.
- [x] Compilation Android Debug et tests Python réussis sur la branche de préparation (run 51034389521). Une compilation complète de la branche combinée est à effectuer après résolution des conflits.
- [ ] Publier la Release v0.14.5 avec APK direct et SHA-256 après fusion.
- [x] Vérifier le résultat final de la collecte réduite 51031781813 : job terminé avec succès ; 96 communes, 188 stations candidates, 94 avec observations, 2 sans station. Aucun score n’est encore calculé.
- [ ] Observer plusieurs exécutions planifiées de la collecte réduite avant de valider sa stabilité.


## Version 0.14.6 — retours après installation de la 0.14.5

- [x] Agrandir le graphique pour aligner ses marges horizontales sur la zone des barres de précipitations.
- [x] Augmenter la hauteur du graphique et réduire l'espace avant la légende ; harmoniser cet espace avec celui entre les deux lignes de légende.
- [x] Centrer horizontalement les deux lignes de légende.
- [x] Après une mise à jour réellement installée, supprimer automatiquement l'ancien APK téléchargé et son entrée DownloadManager ; conserver le fichier si l'installation a été annulée.
- [ ] Vérifier la couverture des stations horaires en Corse (2A et 2B), identifier les CSV et stations disponibles et documenter les éventuelles lacunes.
- [x] Épingler toutes les Actions GitHub sur leurs SHA complets ; retirer les anciens workflows de publication spécifiques aux versions 0.14.2, 0.14.4, 0.14.5 et 0.14.6 du répertoire exécutable ; conserver le workflow générique.
- [x] Valider les tests, les compilations Debug/Release, la signature stable et publier la Release v0.14.6 avec MeteoComparateur.apk et son SHA-256 (runs 51065552870, 51065981035 et 51065981043).
- [ ] Tester sur le HONOR la mise à jour 0.14.5 vers 0.14.6 et vérifier la suppression automatique du fichier APK téléchargé.


## Version 0.14.7 — sécurité et fiabilité

- [x] Générer localement une clé Android RSA 4096 dédiée et vérifier son certificat SHA-256 ; empreinte : `9c7db8b25984308c3b50898a3ac51d3aa4cacff375f9801b26890a52172c1757`.
- [x] Configurer les quatre secrets GitHub du keystore (aucune valeur secrète dans le dépôt).
- [x] Deux sauvegardes hors ligne distinctes du JKS confirmées par le propriétaire.
- [x] Préparer Gradle et les workflows pour les secrets, avec clé jetable pour les PR, contrôle d'empreinte et validation de provenance des tags ; compilation PR #279 réussie.
- [x] Fusionner la migration de signature dans `main` (PR #21).
- [ ] Lancer le workflow `Build Android APK` manuellement sur `main` pour vérifier que les quatre secrets sont accessibles et que Debug/Release sont signés avec le nouveau certificat.
- [ ] Récupérer l'APK Release validé et préparer la réinstallation unique sur le téléphone.
- [x] Vérifier le certificat de signature de l’APK téléchargé avant d’ouvrir l’installateur Android (empreinte actuelle épinglée, à remplacer lors de la migration de clé).
- [x] Retirer ACCESS_FINE_LOCATION et ne demander que ACCESS_COARSE_LOCATION ; utiliser le fournisseur réseau pour « Ma position ».
- [x] Déplacer la destination des collectes automatiques vers la branche dédiée reliability-data ; l’application lit désormais le résumé depuis cette branche.
- [x] Configurer et vérifier les règles GitHub actives : protection de main (Pull Request obligatoire, suppressions et force-push bloqués) et protection des tags v* (modification et suppression bloquées).
- [x] Vérifier le SHA-256 de l’APK téléchargé à partir du champ `digest` de l’asset GitHub Release, puis contrôler le certificat de signature attendu avant d’ouvrir l’installateur. `SHA256SUMS.txt` reste publié comme contrôle externe.
- [ ] Généraliser et tester sur téléphone le nettoyage des anciens APK et des entrées DownloadManager.
- [ ] Vérifier la couverture des stations horaires en Corse (2A et 2B).
- [ ] Tester sur le HONOR la mise à jour et les permissions de localisation de la version 0.14.7.

## Évolutions fonctionnelles après sécurisation

- [ ] Reprendre les améliorations de l’interface : finition visuelle et ergonomique des écrans, graphiques et légendes.
- [ ] Étudier la recommandation automatique du meilleur modèle à partir des scores de fiabilité historiques, avec seuil d’échantillons et niveau de confiance.
- [ ] Poursuivre le suivi des collectes nationales, de la qualité des observations et des scores de fiabilité.

## Vérifications du 22 décembre 2026 — état après PR #16

- [x] PR #15 fusionnée : préparation de la 0.14.7, retrait de la localisation fine, séparation de la branche reliability-data et nettoyage des APK téléchargés.
- [x] PR #16 fusionnée : documentation du contrôle SHA-256 de l'APK et du certificat avant installation.
- [x] Contrôle de compilation Debug après intégration du SHA-256 : run Actions 51069793000 réussi.
- [x] Règlesets GitHub vérifiés par l'API : « Protection de main » et « Protection des versions publiées » sont actifs ; aucun approbateur obligatoire afin de permettre le travail en solo.
- [x] Collecte fiabilité #46 terminée avec succès. Le résumé contient 96 communes et a été actualisé le 22/12/2026 à 12:00 UTC.
- [x] Chaumont : deux stations candidates confirmées — CHAUMONT-SEMOUTIERS (52469001, 7,2 km) et BOURDONS_SAPC (52061002, 16,6 km). Les deux disposent de 377 observations chargées dans le résumé.
- [ ] Aucun score général ou mensuel n'est encore disponible. Respecter le délai d'observation de 96 h et le minimum de 24 échantillons avant tout classement ; ne pas présenter une fiabilité avant que les scores existent.
- [ ] Publier la 0.14.7 uniquement après réussite des contrôles de signature avec la nouvelle clé et accord explicite de l'utilisateur pour la réinstallation unique. Ne pas supprimer l'application actuelle avant cette étape.

## Mise à jour du 22 décembre 2026 — interface et migration HONOR

Cette section remplace les états antérieurs de la migration 0.14.7 : l'APK de transition signé avec la nouvelle clé a été installé sur le HONOR. La version 0.14.7 démarre et les quatre fournisseurs météo ont été testés. La Release GitHub 0.14.7 n'est pas encore publiée.

- [x] Générer et vérifier la nouvelle clé de signature, sauvegarder le JKS deux fois hors ligne et configurer les quatre secrets GitHub.
- [x] Fusionner la migration de signature (PR #21) et sa documentation (PR #22).
- [x] Compiler sur main avec les secrets réels : Debug et Release signés avec le certificat attendu ; run Actions #282 réussi.
- [x] Préparer et vérifier l'APK de transition et son SHA-256 ; installer la version 0.14.7 sur le HONOR après désinstallation unique de l'ancienne signature.
- [x] Vérifier le démarrage, la version 0.14.7, les quatre fournisseurs et le parcours de mise à jour intégré après migration.
- [ ] Vérifier la cadence réelle du contrôle automatique hebdomadaire et la prochaine mise à jour sans désinstallation.
- [x] Élargir le graphique de température : marges intérieures symétriques réduites à 28 dp.
- [x] Remplacer le logo dessiné dans l'application par la même ressource d'icône que celle du menu Android ; supprimer l'ancien dessin devenu inutile.
- [ ] Installer la prochaine compilation sur le HONOR et confirmer visuellement la largeur du graphique et l'identité du logo.
- [ ] Publier la Release 0.14.7 avec APK direct et SHA-256 lorsque la validation finale de l'interface sera terminée.
- [ ] Poursuivre la fiabilité : attendre les 96 h de recul et au moins 24 observations valides par indicateur avant d'afficher les premiers scores.

## Mise à jour du 22 décembre 2026 — réseau national de fiabilité et branches

### Nouvelle méthode de fiabilité

La méthode nationale automatique remplace l'ancien projet de sélection manuelle de cinq villes et de stations dans les paramètres. Ces deux demandes ne sont plus des tâches à réaliser.

- [x] Construire automatiquement un réseau d'environ 96 communes de référence, une par département métropolitain, en conservant les points prioritaires configurés.
- [x] Rechercher automatiquement les deux stations Météo-France les plus proches de chaque commune, dans un rayon maximal de 80 km, en incluant les départements voisins.
- [x] Garder les observations et les scores séparés par station ; la première candidate sert de référence par défaut.
- [x] Retirer de la feuille de route la sélection manuelle de deux stations et la sélection de cinq villes dans les paramètres : ces fonctions appartenaient à l'ancienne architecture et sont remplacées par le réseau national automatique.
- [ ] Continuer à surveiller la couverture géographique, les données manquantes et la qualité des stations candidates.
- [ ] Attendre les 96 heures de recul et au moins 24 échantillons valides par métrique avant de présenter des scores.

### Audit des branches GitHub

Contrôle de la liste des branches après la fusion de la PR #23 :

- [x] Vérifier les 14 branches obsolètes identifiées précédemment : 13 ne sont plus présentes.
- [ ] Supprimer la dernière branche de cette liste encore présente : `security/release-signing-secrets` (travail déjà fusionné dans la PR #21).
- [x] Examiner `feature/android-foundation` : ancienne base Android divergente, sans fonctionnalité à reprendre dans `main` ; branche obsolète, suppression recommandée.
- [x] Examiner `work/stabilisation-fiabilite-interface-update` : contient l'ancien système de cinq villes et de choix manuel de station, remplacé par le réseau national ; branche obsolète, suppression recommandée.
- [ ] Supprimer ces deux branches anciennes après examen.
- [ ] Supprimer `ui/graph-width-launcher-logo` après fusion de la PR #23 (branche de travail désormais inutile).
- [x] Préserver `main`, `reliability-data` et `ui-retours-2026-12-22`.
- [x] Ne modifier aucun workflow de nettoyage des anciennes exécutions GitHub Actions.

Note opérationnelle : l'intégration GitHub utilisée pour cette session permet d'inspecter les branches et les comparaisons, mais n'expose pas d'action de suppression de référence Git. Les suppressions restantes ne peuvent donc pas être exécutées par cette intégration.


## Mise à jour du 23 décembre 2026 — état réel après la version 0.14.8

- [x] Release v0.14.8 publiée et installée automatiquement sur le HONOR depuis la 0.14.7.
- [x] Logo du raccourci Android actualisé après redémarrage du téléphone.
- [x] Contrôle utilisateur : aucun APK résiduel dans le gestionnaire de téléchargements après mise à jour.
- [x] PR #28 fusionnée : correction du changement de branche local lors de la publication des données sur `reliability-data` ; build Android et revue de maintenance verts.
- [ ] Confirmer la publication effective des données par la prochaine collecte planifiée après PR #28.

## Évolutions ajoutées après revue indépendante

### Publication et signature
- [ ] Pour chaque nouvelle version, créer d'abord une PR dédiée qui incrémente `versionName` et `versionCode`, vérifier les contrôles CI et fusionner avant de créer le tag de Release.
- [ ] Après publication, contrôler l'empreinte SHA-256 du certificat de l'APK réellement publié et la comparer à l'empreinte de référence : `9c7db8b25984308c3b50898a3ac51d3aa4cacff375f9801b26890a52172c1757`.

### Conservation et croissance de reliability-data
- [ ] Mesurer périodiquement la taille du dépôt, des trois JSON et de l'historique Git de `reliability-data`.
- [ ] Conserver la rétention des observations brutes (14 jours actuellement) et les agrégats utiles aux scores.
- [ ] Définir une stratégie de compactage de l'historique Git : garder le dernier état exploitable et les agrégats, puis purger périodiquement les anciens commits ou déplacer les archives historiques vers un stockage adapté. Toute réécriture de l'historique de la branche dédiée devra être explicitement contrôlée et testée avant activation.

### Tests de la mise à jour Android
- [ ] Extraire la comparaison des numéros de version dans une fonction Kotlin pure et ajouter des tests unitaires (versions simples, suffixes, nombres à plusieurs chiffres et égalité).
- [ ] Extraire les contrôles déterministes de l'APK (format SHA-256, calcul du hash, paquet attendu et certificat) en composants testables.
- [ ] Ajouter des tests Kotlin pour hash correct/incorrect, SHA absent ou mal formé, paquet différent et certificat inattendu ; conserver un test d'intégration sur téléphone pour le parcours réel Android.

### Sources, attribution et confidentialité
- [ ] Finaliser l'écran À propos : attribution explicite à Open-Meteo, Infoclimat, MET Norway et Météo-France (observations), avec liens vers les sources et licences/conditions.
- [x] Ajouter une information de confidentialité indiquant que les coordonnées de la ville ou de la position choisie sont transmises aux services météo interrogés et qu'aucune localisation en arrière-plan n'est utilisée (PR de transparence à préparer).
- [ ] Vérifier périodiquement les conditions : Open-Meteo (usage gratuit non commercial et attribution CC BY), Infoclimat (usage raisonnable non commercial, plafond annoncé de 5 000 requêtes/24 h et moins d'une requête/s, lien source), MET Norway (User-Agent identifiable, attribution CC BY 4.0 et logs pouvant inclure IP/coordonnées), observations Météo-France (Licence Ouverte Etalab 2.0, mention de la source et de la mise à jour).

### Règles statistiques à définir avant le classement des modèles
- [ ] Température : erreur absolue moyenne (MAE), calculée séparément par échéance (+6 h, +12 h et +24 h), par station et par modèle.
- [ ] Pluie : comparaison binaire « pluie prévue / pluie observée » sur des fenêtres strictement comparables ; définir le seuil de pluie et publier les effectifs (hits, fausses alertes, pluies manquées, rejets corrects) ainsi qu'un score adapté aux événements rares.
- [ ] Ne pas classer la pluie sur quelques événements : définir un minimum d'observations totales et d'événements pluvieux ; afficher « pas assez de données » tant que le seuil n'est pas atteint.
- [ ] Définir les seuils minimums avant de publier un « meilleur modèle » ; ne jamais désigner de gagnant avec un échantillon insuffisant.
- [ ] Documenter l'écart d'altitude entre la station d'observation et la maille du modèle ; afficher cet écart et ne pas appliquer de correction d'altitude sans méthode validée.
- [ ] Garder distincts les cumuls Infoclimat sur 3 h et les observations horaires tant que les fenêtres ne sont pas harmonisées.

### Interface et nouvelles sources
- [ ] Reprendre le résumé 24 h en haut de l'écran (min/max, pluie cumulée, vent maximal et indicateur de disponibilité).
- [ ] Ajouter un mode sombre cohérent avec Android, avec vérification du contraste et des graphiques.
- [ ] Ajouter des descriptions TalkBack aux boutons, icônes, graphiques et éléments interactifs ; vérifier l'ordre de lecture et les tailles de cibles.
- [ ] Étudier UKMO comme cinquième source uniquement après stabilisation des quatre sources actuelles, en vérifiant accès, licence, attribution, fréquence et coût éventuel.

