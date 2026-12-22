# Feuille de route — Météo Comparateur

Mise à jour : 22 décembre 2026. La branche de travail prépare la 0.14.4. Les retours d'interface de la 0.14.3 sont intégrés ; la compilation, les tests et la collecte nationale complète restent à valider.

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
- [x] Étendre le collecteur à trois communes géographiquement réparties par département, en conservant Chaumont, Laon et Notre-Dame-de-Monts comme points prioritaires.
- [x] Réutiliser le catalogue des ressources et chaque CSV départemental téléchargé au cours d'une même exécution.
- [x] Ajouter les précipitations à l'archive et au score de fiabilité, avec comparaison uniquement des fenêtres horaires complètes d'une heure et contrôle qualité Météo-France.
- [x] Ajouter la vérification des Releases GitHub, le téléchargement par DownloadManager et le lancement guidé de l'installateur Android.
- [x] Actualiser le README, le cahier des charges et les documents d'architecture, collecte et publication pour supprimer les consignes obsolètes.
- [x] Syntaxe et tests Python validés par le workflow Android sur le commit applicatif courant (y compris les deux scénarios de département corse absent).
- [x] Compilation Android Debug et Release 0.14.4 réussie sur le commit applicatif 8f09f02 ; tests Python intégrés également réussis.
- [ ] Collecte nationale : le premier essai optimisé a traité 318 communes et les 109 fichiers départementaux en environ 8 minutes, puis a échoué sur l'absence de CSV horaire pour le 2A. Le correctif Corse est intégré et testé. Le run #42 est encore indiqué « in_progress » par l'API GitHub ; les étapes syntaxe et tests sont réussies, mais la récupération des prévisions/observations n'a pas encore publié de résultat. Vérifier la couverture, les stations et les fichiers dès la fin du run.
- [ ] Vérifier que les stations prioritaires historiques ne sont pas dupliquées parmi les communes sélectionnées automatiquement.
- [ ] Valider les scores de pluie sur les observations réelles ; confirmer les unités et la convention temporelle RR du CSV Météo-France.
- [x] Tester sur le HONOR sous Android 13 les écrans et parcours de la version 0.14.3 (confirmation utilisateur).
- [ ] Tester la mise à jour intégrée depuis la 0.14.3 vers la prochaine version (0.14.4), avec la même signature.
- [x] Les trois ajustements d'interface demandés sont intégrés dans la branche 0.14.4 ; contrôle visuel final à faire après installation de l'APK.

## Publication

- [x] Créer la Release GitHub `v0.14.2` à partir du commit exact de la version 0.14.2, avec son APK Release et son SHA-256. L'APK distribué devra toutefois être revérifié après le signalement de version 0.14.1.
- [ ] Fusionner la branche après réussite des tests et validation de la collecte nationale.
- [x] Release GitHub `v0.14.3` publiée depuis le commit applicatif testé `9c8307c`, avec `MeteoComparateur.apk` et `SHA256SUMS.txt`.
- [ ] Publier la Release GitHub `v0.14.4` après validation nationale. Le workflow automatique est déjà préparé dans `.github/workflows/publish-v0.14.4.yml` et se déclenchera après fusion dans `main`.

## Prochaine version 0.14.4 — ajustements d'interface demandés

- [x] Graphique : retirer les valeurs numériques min/max de l'axe vertical tout en conservant les lignes de repère et les graduations horaires de 6 h.
- [x] Graphique : réduire l'espace vertical entre le graphique et sa légende.
- [x] Précipitations : rééquilibrer les marges du tableau pour le centrer dans sa carte.
- [x] Afficher le numéro de version réel depuis les métadonnées Android, et non depuis un texte codé en dur.
- [x] Valider la compilation Debug et Release et les tests Python de la version 0.14.4 (run Actions 51021356343).
- [ ] Tester sur le HONOR la mise à jour intégrée depuis la 0.14.3 vers la 0.14.4.

## Contrôles de qualité sur plusieurs jours

- [ ] Contrôler les horaires, unités et valeurs manquantes sur plusieurs jours pour les quatre fournisseurs.
- [ ] Vérifier les erreurs HTTP, les trous de série et la stabilité des caches.
- [ ] Vérifier les scores température, vent et précipitations, les échantillons, le MAE, le biais et le RMSE.
- [ ] Surveiller plusieurs semaines pour confirmer que les communes et stations donnent une couverture géographique représentative.
- [ ] Contrôler la taille des archives et le comportement de la rétention de 14 jours et des agrégats mensuels.

## Audit de sécurité et finition

- [ ] Réaliser une analyse de sécurité du projet et rechercher les secrets ou données sensibles accidentellement versionnés.
- [ ] Vérifier les permissions Android réellement nécessaires et le comportement de l'autorisation d'installation APK.
- [ ] Vérifier les données conservées localement, leur durée de conservation et l'absence de sauvegarde Android non souhaitée.
- [ ] Vérifier les dépendances Gradle, leurs versions et vulnérabilités connues.
- [ ] Vérifier les workflows GitHub Actions, leurs permissions minimales, les actions tierces, le cache et la protection de la clé de signature.
- [ ] Examiner le code historique non utilisé, notamment les éléments NOAA et stockage de secrets, et supprimer uniquement ce qui est confirmé inutile.
- [ ] Mettre à jour le README et les documents techniques après validation finale de la version 0.14.4.
- [ ] Effectuer une validation générale avant de considérer la version comme définitive.

## Points de vigilance

- Les trois communes par département sont choisies automatiquement à partir des communes officielles : la sélection est une couverture statistique de référence, pas une liste de villes personnalisable depuis l'application.
- Les stations les plus proches sont évaluées séparément ; le résumé général utilise la première candidate par défaut. La qualité climatologique (altitude, exposition, environnement) doit encore être vérifiée.
- Un score n'est affiché que si le seuil d'échantillons est atteint. Une collecte réussie ne signifie pas automatiquement qu'un classement est statistiquement fiable.
- Les cumuls de pluie de trois heures d'Infoclimat ne doivent jamais être mélangés avec des observations horaires sans harmonisation préalable.
- La clé persistante de signature ne doit jamais être supprimée ou remplacée après distribution.
- L'installation et la mise à jour intégrées restent soumises à l'autorisation Android explicite d'installer des applications provenant de cette source.
