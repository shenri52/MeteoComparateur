# Méthode Confort / Risque — spécification de travail

Mise à jour : 26 décembre 2026.

## Objectif et limites

La fonctionnalité évalue les conditions météo prévues sur les prochaines 24 heures et repère des créneaux continus d'au moins deux heures. Elle ne constitue ni une prévision officielle, ni un bulletin de vigilance, ni une expertise humaine. Les résultats sont des estimations automatisées à partir de modèles numériques.

MeteoVerif ne dispose d'aucune relecture ou validation par un prévisionniste. Plusieurs modèles concordants ne remplacent pas cette expertise. À l'inverse, Météo-France indique que la Vigilance est déterminée de manière collégiale par ses prévisionnistes, en croisant les modèles, les scénarios et la sensibilité locale des territoires. Le niveau officiel est donc un garde-fou de sécurité obligatoire.

## Deux évaluations indépendantes

- **Confort :** quatre niveaux, de Très favorable à Déconseillé. Il décrit l'agrément des conditions.
- **Risque :** quatre niveaux, de Très faible à Très élevé. Il décrit les dangers météorologiques potentiels.

Un bon confort ne peut jamais diminuer le risque. Le niveau de risque d'un créneau est déterminé séparément, à partir du phénomène le plus défavorable et de l'heure la plus défavorable du créneau.

## Plancher officiel Météo-France — règle impérative

Correspondance directe de la vigilance départementale maximale : vert → risque 1 ; jaune → risque 2 ; orange → risque 3 ; rouge → risque 4.

Pour chaque heure, le risque MeteoVerif est au minimum égal au niveau officiel applicable à la date locale et au département. Il peut lui être égal ou supérieur, jamais inférieur. Si les modèles calculent un niveau inférieur, il est relevé au niveau officiel. Une bonne moyenne ou l'accord de plusieurs modèles ne peut pas abaisser ce plancher.

Le calcul doit sélectionner le bulletin du bon jour. Un créneau qui traverse minuit doit utiliser la vigilance d'aujourd'hui pour les heures d'aujourd'hui et celle de demain pour les heures de demain. Ne jamais prolonger automatiquement le bulletin du jour au lendemain.

Si le niveau officiel applicable n'est pas disponible ou ne peut pas être interprété sans ambiguïté, ne pas supposer le vert et ne pas afficher de niveau de risque numérique : afficher « Risque non évaluable — vigilance officielle indisponible ». Les données de prévision peuvent rester consultables, mais aucune carte ne doit laisser croire que le plancher a été vérifié.

## Agrégation prudente des modèles

1. Préserver les données de chaque modèle et leur horodatage exact ; ne pas calculer une moyenne globale pour décider du risque.
2. Évaluer séparément chaque phénomène et chaque variable pertinente.
3. Un signal dangereux valide d'un modèle ne doit pas être effacé par des modèles plus favorables. L'expliquer comme signal isolé si les autres modèles divergent.
4. En cas d'incertitude ou de désaccord, retenir le confort moins favorable et le risque plus élevé.
5. Une donnée absente n'est jamais interprétée comme une condition sûre. Si une variable indispensable manque, limiter la conclusion et l'indiquer.
6. Ne pas traiter les modèles comme des votes statistiquement indépendants : identifier le modèle réel derrière chaque flux et ses limites.
7. Évaluer la durée : un phénomène bref et un phénomène persistant ne doivent pas être décrits comme équivalents, sans pour autant ignorer une rafale ou un épisode intense de courte durée.

## Phénomènes

### Vent

Évaluer séparément le vent moyen et les rafales. Pour chaque heure, conserver le maximum des signaux de risque valides, sans substituer une moyenne de modèles au signal le plus défavorable. Distinguer inconfort et danger, et tenir compte de la durée du vent soutenu. Les seuils de MeteoFrance relatifs aux vents violents (vent moyen d'au moins 89 km/h) et aux rafales dangereuses varient selon le contexte et le territoire ; ils constituent des repères de danger météorologique, pas des seuils d'inconfort pour toute activité.

### Température

Évaluer chaleur et froid à partir de la température de l'air et, lorsqu'elle est fournie, de la température apparente. L'humidité est utile pour la chaleur ; le vent pour le refroidissement éolien. Tenir compte de la durée d'exposition. Ne pas inventer une température ressentie pour les sources qui ne la fournissent pas ; une formule calculée par MeteoVerif devra être documentée et testée séparément avant utilisation.

### Pluie et phénomènes associés

Évaluer quantité, intensité, probabilité et durée avec les intervalles réels de chaque source. Ne pas convertir un cumul Infoclimat sur trois heures en trois valeurs horaires artificielles. Les pluies fortes et orages peuvent produire des effets dangereux localisés ; les seuls cumuls météo ne suffisent toutefois pas à diagnostiquer un risque d'inondation, qui dépend aussi des sols, des bassins versants et des cours d'eau.

## Créneaux

- Horizon : prochaines 24 heures, en heure locale ; calcul interne sur les instants UTC.
- Durée minimale : deux heures continues.
- Confort du créneau : retenir la condition la moins favorable rencontrée pendant la fenêtre.
- Risque du créneau : retenir le niveau le plus élevé rencontré pendant la fenêtre, puis appliquer le plancher officiel correspondant à chaque date couverte.
- Un risque élevé ou très élevé ne peut pas être compensé par un confort favorable. Les règles exactes de sélection et de classement des créneaux restent à définir avec les seuils chiffrés.

## Données actuellement disponibles dans l'application

- AROME HD, ARPEGE Europe, DWD ICON Europe et UKMO Global : température, température apparente, humidité, vent moyen, rafales, pluie horaire et probabilité de pluie.
- MET Norway (flux ECMWF HRES) : température, humidité, vent moyen, rafales et précipitations par échéance ; pas de température apparente ni de probabilité de pluie dans l'intégration actuelle.
- Infoclimat GFS : température, humidité, vent moyen et cumul de pluie sur trois heures ; pas de rafales ni de température apparente dans l'intégration actuelle.

Ces données doivent être vérifiées à chaque échéance et par variable. L'absence d'une donnée chez un fournisseur ne doit pas être compensée par une valeur inventée.

## Seuils encore à définir et valider

Aucun seuil d'inconfort ou de risque spécifique à MeteoVerif n'est considéré comme définitivement validé dans ce document. Il reste à établir, avec sources et tests :

- vent moyen : inconfort, gêne importante et danger ;
- rafales : gêne, danger bref et danger extrême ;
- chaleur : température apparente, humidité et durée ;
- froid : température apparente, vent et durée ;
- pluie : intensité, cumul sur 1 h et 3 h, persistance ;
- gestion des données manquantes, divergences et signaux isolés ;
- seuils de confort distincts des seuils de risque.

Les seuils officiels de Vigilance Météo-France ne doivent pas être présentés comme une grille universelle d'inconfort ou de sécurité pour toutes les activités.

## Tests obligatoires avant activation

- Tests unitaires de chaque seuil, borne et transition de niveau.
- Tests avec un modèle très défavorable et tous les autres favorables : le signal dangereux ne doit pas disparaître.
- Tests avec données manquantes : aucune valeur manquante ne devient « zéro » ou « aucun danger ».
- Tests des quatre niveaux officiels, y compris égalité exacte et relèvement d'un niveau calculé inférieur.
- Tests de changement de date locale et de créneau traversant minuit, avec vigilances différentes aujourd'hui et demain.
- Tests de vigilance absente, périmée, mal formée ou impossible à associer au département : aucun niveau numérique ne doit être affiché.
- Tests de pluie Infoclimat sur trois heures sans ventilation horaire artificielle.
- Vérifier que le confort et le risque restent indépendants.
- Conserver l'algorithme actuel jusqu'à réussite de l'ensemble des tests et revue du code.
