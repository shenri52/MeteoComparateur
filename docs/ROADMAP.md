# Feuille de route — Météo Comparateur

Mise à jour : 22 décembre 2026. La collecte nationale est en cours de validation sur la branche 0.14.3. Les ajustements d'interface demandés après essai de la 0.14.3 sont réservés à la version suivante (0.14.4).

## Confirmé sur la version 0.14.2

- [x] La mise à jour Android de 0.13.1 vers 0.14.2 a fonctionné sans désinstallation (confirmation utilisateur).
- [x] Collecte de Chaumont, Laon et Notre-Dame-de-Monts terminée avec succès, run GitHub Actions 51003047443.
- [x] Les trois villes disposent de deux stations Météo-France candidates dans le résumé central.
- [x] Version 0.14.2 compilée Debug et Release ; identifiant de paquet et certificat contrôlés.
- [x] Release GitHub v0.14.2 créée depuis le commit source exact. Le versionName Gradle était bien 0.14.2 ; le libellé affiché dans l'application était resté codé en dur à 0.14.1. Le libellé doit devenir dynamique dans la prochaine version.
- [x] Corrections UTC, unités explicites, fenêtres de pluie, graphique, écran À propos et ergonomie intégrées dans 0.14.2.
- [x] Clé de signature persistante maintenue par GitHub Actions.

## Branche 0.14.3 — développements réalisés, contrôles en attente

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
- [x] Syntaxe et tests Python validés sur le dernier commit de la branche (tests de sélection, qualité RR1/QRR1, fenêtres de pluie et réutilisation des CSV départementaux).
- [x] Compilation Android 0.14.3 réussie sur le commit applicatif d7103def ; les derniers changements concernent uniquement le collecteur et ses tests.
- [ ] Vérifier la durée réelle et les limites de la collecte nationale : 318 communes générées dans 109 départements au dernier lancement, trois communes par département attendu, deux stations candidates, erreurs et volume de données. Le premier essai avait été interrompu après 25 minutes ; le nouveau collecteur optimisé est en cours de test avec une limite de 60 minutes.
- [ ] Vérifier que les stations prioritaires historiques ne sont pas dupliquées parmi les communes sélectionnées automatiquement.
- [ ] Valider les scores de pluie sur les observations réelles ; confirmer les unités et la convention temporelle RR du CSV Météo-France.
- [x] Tester sur le HONOR sous Android 13 les écrans et parcours de la version 0.14.3 (confirmation utilisateur).
- [ ] Tester la mise à jour intégrée depuis la 0.14.3 vers la prochaine version (0.14.4), avec la même signature.
- [ ] Réserver les prochains contrôles d'interface à la validation des trois ajustements 0.14.4 ci-dessous.

## Publication

- [x] Créer la Release GitHub `v0.14.2` à partir du commit exact de la version 0.14.2, avec son APK Release et son SHA-256. L'APK distribué devra toutefois être revérifié après le signalement de version 0.14.1.
- [ ] Fusionner la branche 0.14.3 après réussite des tests et validation.
- [ ] Confirmer la présence de la Release GitHub `v0.14.3` : l'APK a été récupéré depuis Actions, mais aucune Release v0.14.3 n'apparaît actuellement dans l'API GitHub.

## Prochaine version 0.14.4 — ajustements d'interface demandés

- [ ] Graphique : retirer les valeurs minimales et maximales affichées au milieu du graphique, en conservant les graduations/repères du graphique.
- [ ] Graphique : réduire l'espace vertical entre le graphique et sa légende.
- [ ] Précipitations : centrer le tableau dans l'espace qui lui est réservé.
- [ ] Afficher le numéro de version réel depuis les métadonnées Android, et non depuis un texte codé en dur.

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
- [ ] Mettre à jour le README et les documents techniques après les derniers changements de la version 0.14.3.
- [ ] Effectuer une validation générale avant de considérer la version comme définitive.

## Points de vigilance

- Les trois communes par département sont choisies automatiquement à partir des communes officielles : la sélection est une couverture statistique de référence, pas une liste de villes personnalisable depuis l'application.
- Les stations les plus proches sont évaluées séparément ; le résumé général utilise la première candidate par défaut. La qualité climatologique (altitude, exposition, environnement) doit encore être vérifiée.
- Un score n'est affiché que si le seuil d'échantillons est atteint. Une collecte réussie ne signifie pas automatiquement qu'un classement est statistiquement fiable.
- Les cumuls de pluie de trois heures d'Infoclimat ne doivent jamais être mélangés avec des observations horaires sans harmonisation préalable.
- La clé persistante de signature ne doit jamais être supprimée ou remplacée après distribution.
- L'installation et la mise à jour intégrées restent soumises à l'autorisation Android explicite d'installer des applications provenant de cette source.
