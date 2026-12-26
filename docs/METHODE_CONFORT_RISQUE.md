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

Évaluer séparément le vent moyen et les rafales. Pour chaque heure, conserver le maximum des signaux de risque valides, sans substituer une moyenne de modèles au signal le plus défavorable. Distinguer inconfort et danger, et tenir compte de la durée du vent soutenu. Les seuils de Météo-France relatifs aux vents violents (vent moyen d'au moins 89 km/h) et aux rafales dangereuses varient selon le contexte et le territoire ; ils constituent des repères de danger météorologique, pas des seuils d'inconfort pour toute activité.

### Repères documentés et précautions de mesure

Météo-France distingue le vent moyen (moyenne sur 10 minutes, mesurée à 10 m) et la rafale maximale. Un vent moyen atteignant 89 km/h correspond au début de la force 10 Beaufort et est qualifié de vent violent, mais Météo-France précise que le seuil varie selon les régions, notamment sur les littoraux et dans le Sud-Est. Pour les rafales, Météo-France indique environ 100 km/h dans l'intérieur des terres, avec des seuils plus élevés dans certaines régions. Ces valeurs sont des repères de danger, pas des seuils universels pour tous les départements ni des seuils d'inconfort.

Depuis juin 2026, Météo-France qualifie les rafales observées à partir du maximum des moyennes sur 3 secondes. Les variables de vent utilisées par MeteoVerif n'ont toutefois pas toutes la même définition selon leur fournisseur :

- **Open-Meteo** décrit `wind_speed_10m` comme une valeur instantanée à 10 m et `wind_gusts_10m` comme le maximum de l'heure précédente. Sa documentation générale ne précise pas la durée de moyennage utilisée pour cette rafale. Il ne faut donc pas lui attribuer automatiquement la définition Météo-France de 3 secondes.
- **MET Norway / Locationforecast** décrit `wind_speed` comme un vent moyen sur 10 minutes à 10 m et `wind_speed_of_gust` comme la rafale maximale de la période, moyennée sur 3 secondes à 10 m. Cette définition de durée est cohérente avec la référence de rafale 3 secondes de Météo-France, mais elle ne garantit pas à elle seule une équivalence complète des méthodes de prévision, des échéances ou des conditions locales.
- Pour toute autre source ou évolution d'API, vérifier la documentation de la variable réellement consommée avant de lui attribuer une définition.

En conséquence, conserver la valeur, l'unité, l'heure, la source et la sémantique documentée de chaque variable. Ne pas comparer directement des valeurs de rafales dont les définitions sont inconnues ou différentes ; en l'absence de correspondance documentée, les traiter comme des indicateurs propres à leur source et conserver une marge de prudence.

### Proposition de traitement pour MeteoVerif

- **Confort lié au vent moyen :** utiliser des plages progressives inspirées des forces Beaufort, car le vent soutenu détermine largement la gêne continue. Les limites exactes restent à calibrer et ne sont pas encore validées.
- **Risque lié au vent moyen :** considérer 89 km/h comme repère fort de danger météorologique, jamais comme un seuil en dessous duquel tout risque serait nul. Le plancher de vigilance départementale continue de s'appliquer.
- **Risque lié aux rafales :** traiter séparément les pointes, même courtes. Une rafale isolée ne doit pas être diluée dans la moyenne horaire. Le repère d'environ 100 km/h dans l'intérieur des terres est à contextualiser selon la région et la nature de l'épisode.
- **Durée :** le vent moyen soutenu augmente la durée d'exposition ; une rafale peut toutefois créer un danger bref et immédiat. Les deux contributions doivent être évaluées séparément, puis le niveau le plus défavorable est retenu.
- **Contexte local :** ne pas inventer une correction littorale, montagnarde ou régionale sans donnée géographique fiable et règle documentée. Le niveau officiel Météo-France prend déjà en compte la sensibilité du territoire ; il reste le plancher.
- **Données des modèles :** convertir les unités si nécessaire, sans modifier la sémantique de la variable. Une absence de rafales chez un fournisseur ne signifie pas rafales nulles.

**Conséquence pour les seuils :** les repères 89 km/h en vent moyen et environ 100 km/h en rafales intérieures ne suffisent pas à construire seuls les quatre niveaux de risque. Ils permettent de situer la zone de danger fort, mais les niveaux intermédiaires doivent être définis avec prudence, documentés et testés ; les seuils de confort doivent rester distincts.

Sources consultées :
- Météo-France, « Vent : quels dangers et comment s'en protéger » : https://meteofrance.com/vigilance-et-securite/vent-quels-dangers-et-comment-sen-proteger
- Vigilance Météo-France, « Dangers météorologiques Vent » : https://vigilance.meteofrance.fr/fr/dangers-meteorologiques-vent
- Météo-France, « Comment la Vigilance est-elle élaborée ? » : https://meteofrance.com/vigilance-et-securite/comment-la-vigilance-de-meteo-france-est-elle-elaboree
- Météo-France, « Météo-France adopte une nouvelle référence pour les rafales » : https://meteofrance.fr/missions/observer-prevoir/meteo-france-adopte-une-nouvelle-reference-pour-les-rafales
- Open-Meteo, documentation des variables de prévision : https://open-meteo.com/en/docs
- MET Norway, Locationforecast data model : https://docs.api.met.no/doc/locationforecast/datamodel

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

- AROME HD, ARPEGE Europe, DWD ICON Europe et UKMO Global : température, température apparente, humidité, vent moyen, rafales, pluie horaire et probabilité de pluie via Open-Meteo. Pour les variables de vent, appliquer les réserves de définition Open-Meteo ci-dessus.
- MET Norway (flux ECMWF HRES) : température, humidité, vent moyen, rafales et précipitations par échéance ; pas de température apparente ni de probabilité de pluie dans l'intégration actuelle. La documentation MET Norway définit le vent moyen sur 10 minutes et la rafale comme une moyenne sur 3 secondes.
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
