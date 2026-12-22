# Feuille de route — MeteoComparateur

Mise à jour : 22 décembre 2026. Cette feuille distingue les éléments réellement intégrés, ceux vérifiés automatiquement et les validations qui nécessitent encore un recul statistique ou un essai sur téléphone.

## Réalisé

### Fiabilité et observations
- [x] Source d'observation principale : CSV horaires Météo-France publiés sur data.gouv.fr.
- [x] Détection dynamique de la ressource départementale la plus récente.
- [x] Chaumont configurée comme ville de validation.
- [x] Recherche des stations dans le département principal et les départements limitrophes déclarés : 52, 10, 21, 51, 55, 70 et 88.
- [x] Sélection des deux stations les plus proches dans un rayon maximal de 80 km.
- [x] Scores et archives séparés par station ; aucun mélange des séries.
- [x] Choix de la station depuis Paramètres, conservé localement sur le téléphone.
- [x] Tests unitaires de normalisation des départements, recherche géographique, sélection explicite et séparation des scores.
- [x] Collecte réelle multi-départements réussie : sept fichiers départementaux chargés, aucune erreur de département, deux stations candidates, 359 observations horaires par station et aucune erreur de prévision sur le run de validation.
- [x] Collecte automatique toutes les six heures, indépendante de l'ouverture de l'application.

### Interface
- [x] Nouvelle base d'accueil avec logo comparatif.
- [x] Sélecteur de ville et localisation ponctuelle.
- [x] Accès rapide au résumé, au détail horaire et à la fiabilité.
- [x] Paramètres avec sélection de villes suivies et de station de référence.
- [x] Version affichée mise à jour en 0.14.1.
- [x] Logo de l'accueil redimensionné et aligné sur l'icône ; dessin de l'icône replacé dans la zone de sécurité de l'icône adaptative.
- [x] Nom Android : « Météo Comparateur », sans majuscules forcées.

### Compilation et signature
- [x] Version 0.14.1 / versionCode 18, APK Debug et Release compilées avec succès.
- [x] Compilation Debug et Release personnelle réussie pour la 0.14.1 (CI PR #4, run 50997260786).
- [x] Identifiant de paquet identique pour les deux variantes : `fr.meteocomparateur.debug`.
- [x] Certificat de signature identique pour les deux variantes ; empreinte SHA-256 actuelle : `6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38`.
- [x] APK Debug et APK Release produites comme artefacts distincts.
- [x] PR #3 fusionnée dans `main` (collecte de fiabilité).
- [x] PR #4 fusionnée dans `main` (retours d'interface et version 0.14.1).
- [x] Workflow de maintien de la clé de signature actif tous les cinq jours ; les builds refusent désormais de générer une nouvelle clé en cas de cache manquant.

## À faire — priorités immédiates

### Fiabilité statistique
- [ ] Attendre les premières échéances ayant dépassé 96 heures ; les premières prévisions ne sont pas encore assez anciennes au 22/12/2026.
- [ ] Vérifier les premiers scores réels, leurs échantillons, leur MAE, leur biais et leur RMSE.
- [ ] Surveiller plusieurs semaines pour confirmer que les scores restent cohérents et représentatifs.
- [ ] Vérifier la pertinence climatologique des stations retenues (altitude, exposition, environnement), au-delà de la seule distance.

### Villes suivies
- [ ] Ajouter jusqu'à quatre villes supplémentaires au référentiel central. Seule Chaumont est actuellement configurée ; chaque ville doit avoir des coordonnées de référence et sa liste de départements limitrophes.
- [ ] Après chaque ajout, vérifier les deux stations candidates, leurs distances, la disponibilité des relevés et les éventuelles erreurs de ressources.
- [ ] Vérifier le fonctionnement de la sélection locale de cinq villes dans l'application.

### Mise à jour Android
- [ ] Si la 0.13.3 est encore installée, la désinstaller une seule fois (signature incompatible), puis installer la Release personnelle 0.14.1 ; vérifier l'installation directe sur le téléphone.
- [x] Comparer les certificats des APK 0.13.3 et 0.14.0 : l'ancienne 0.13.3 avait l'empreinte `75b5cbcb1f873afc87e32bf92419b38895c4c797052229a082fc814692e52d2b`, tandis que la nouvelle 0.14.0 utilise `6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38`. Les certificats sont différents : la 0.13.3 ne peut donc pas être mise à jour directement.
- [ ] Vérifier sur le téléphone qu'une version 0.14.1 signée avec la même clé s'installe par-dessus 0.14.0 sans désinstallation.
- [ ] Créer et tester la Release GitHub taguée `v0.14.1`.
- [ ] Développer la détection des nouvelles versions et l'installation guidée depuis l'application. Cette fonction n'est pas encore implémentée.

## À faire — interface et ergonomie

- [x] Recueillir le retour détaillé de l'utilisateur et intégrer les corrections de première passe.
- [x] Refaire l'en-tête de l'accueil : logo cohérent avec l'icône, nom sur une ligne, libellé secondaire supprimé, accès à la localisation par emoji.
- [x] Simplifier le menu : conserver Paramètres et À propos, supprimer les entrées redondantes avec les boutons de navigation.
- [x] Améliorer le graphique : repères horaires toutes les six heures et valeurs min/max colorées à l'extrémité des courbes.
- [x] Rééquilibrer le tableau des pluies et déplacer sa phrase explicative sous le tableau.
- [x] Transformer les sources de la page À propos en boutons sur deux colonnes et retirer « DWD » du libellé Météo Allemagne.
- [x] Ajouter dans Paramètres un parcours de demande d'ajout de ville au référentiel central (ticket GitHub prérempli ; validation centrale toujours nécessaire).
- [ ] Tester tous les écrans sur le téléphone HONOR sous Android 13 : tailles, alignements, défilements, clavier et lisibilité.
- [ ] Vérifier les parcours complets sur l'appareil : ville, actualisation, résumé, détail, paramètres et fiabilité.
- [ ] Ajuster les derniers espacements et libellés après l'essai réel sur le HONOR.

## À faire — données et fournisseurs

- [x] Revue statique des unités, conversions et périodes des quatre fournisseurs ; résultats consignés dans `docs/AUDIT_SOURCES_FIABILITE.md`.
- [ ] Demander explicitement à Open-Meteo les unités Celsius, km/h et mm au lieu de dépendre de ses valeurs par défaut.
- [ ] Corriger le traitement des heures Open-Meteo dans l'application Android : timestamps Unix/UTC, conversion en heure locale uniquement à l'affichage, pour sécuriser les changements d'heure.
- [ ] Aligner le tableau de pluie sur les véritables fenêtres de cumul de 3 h d'Infoclimat ; exclure les périodes qui chevauchent les bornes de l'horizon.
- [ ] Contrôler les erreurs HTTP, valeurs nulles et trous de série sur plusieurs jours pour chaque fournisseur ; la revue du code seule ne valide pas les données réelles.
- [ ] Ajouter les observations horaires de précipitations Météo-France avec leurs codes qualité, puis étudier un score seulement après harmonisation des fenêtres de cumul.
- [ ] Réévaluer l'intégration d'observations Infoclimat seulement si les conditions de jeton, licence et adresse IP sont compatibles avec une collecte automatisée.
- [ ] Garder Plein Champ et Météociel en attente : aucune intégration ni extraction web fragile n'est prévue à ce stade.

## À faire — historique, sécurité et finition

- [ ] Contrôler la taille des archives et le comportement de la rétention sur plusieurs mois.
- [ ] Étudier une visualisation de l'évolution mensuelle de la fiabilité.
- [ ] Réaliser un audit de sécurité : permissions Android, données locales, dépendances, secrets et workflows GitHub.
- [ ] Vérifier les sauvegardes et la pérennité de la clé de signature CI. Ne jamais supprimer ou remplacer cette clé après distribution.
- [ ] Effectuer une validation générale avant de considérer la version comme stabilisée.

## Points de vigilance

- Les scores sont encore vides ou trop peu nombreux : une collecte réussie ne signifie pas encore qu'un classement de modèles est statistiquement fiable.
- L'application ne peut sélectionner que les villes déjà ajoutées au référentiel central. Les paramètres du téléphone ne créent pas de nouvelles collectes GitHub.
- Le choix de station est local à chaque téléphone ; il ne modifie pas les données centrales.
- La clé persistante de CI doit rester stable. Si l'ancienne application a été signée avec un autre certificat, Android imposera une désinstallation unique avant de pouvoir utiliser cette nouvelle chaîne de mises à jour.
- Les APK Release actuelles sont des versions personnelles signées avec la clé de CI, et non des versions destinées au Google Play Store.
