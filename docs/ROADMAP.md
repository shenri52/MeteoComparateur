# Feuille de route — MeteoVerif

Mise à jour : 26 décembre 2026.

Le dépôt utilise le nom MeteoVerif. Les anciennes Releases, leurs tags et leurs APK sont conservés dans l'historique.

## Reste à faire — MeteoVerif

### Version 0.18.6 en préparation
- Finaliser puis intégrer la méthode Confort/Risque sur les prochaines 24 heures.
- Effectuer un seul cycle de tests complet sur le téléphone HONOR après intégration de toutes les évolutions.
- Publier la Release 0.18.6 après validation finale.

## Évolution à terminer — Meilleurs créneaux

L'algorithme actuel reste strictement inchangé jusqu'à validation complète de la nouvelle méthode. AROME 15 min est retiré de l'application et ne participe plus à aucun calcul.

La nouvelle méthode devra couvrir les prochaines 24 heures et distinguer, pour chaque créneau continu d'au moins deux heures, deux évaluations indépendantes :

1. **Confort** : quatre niveaux, de « Très favorable » à « Déconseillé ».
2. **Risque** : quatre niveaux, de « Très faible » à « Très élevé ».

### Règles de prudence impératives

- **Incertitude ou désaccord entre modèles :** retenir le niveau de confort le moins favorable et le niveau de risque le plus élevé parmi les signaux crédibles. Une donnée manquante ne vaut jamais absence de danger.
- **Plancher Météo-France :** le niveau de risque MeteoVerif ne doit jamais être inférieur au niveau correspondant à la vigilance officielle Météo-France applicable. Il peut être égal — c'est parfaitement acceptable — ou supérieur si les prévisions multi-modèles et les conditions horaires le justifient. Si le risque calculé par MeteoVerif est inférieur, il est relevé au minimum au niveau de la vigilance officielle.
- **Vigilance officielle indisponible :** ne pas inventer de niveau Météo-France et ne pas assimiler une absence de donnée à une vigilance verte ; afficher l'indisponibilité et calculer le risque à partir des informations météo disponibles, avec prudence.
- **Aucun masquage par moyenne :** un signal dangereux crédible d'un modèle ne doit pas être effacé par la moyenne des autres.
- **Séparation confort/risque :** un bon confort ne peut jamais compenser un risque important ou élevé.

La correspondance est directe : **vert → risque 1 (Très faible), jaune → risque 2 (Modéré), orange → risque 3 (Élevé), rouge → risque 4 (Très élevé)**. Le niveau départemental maximal officiel du jour constitue donc le plancher du risque affiché pour les créneaux de cette journée : le risque MeteoVerif peut être égal ou supérieur, jamais inférieur. Cette règle est volontairement prudente ; la vigilance officielle est départementale et peut concerner des phénomènes précis, elle ne fournit pas une prévision horaire locale. Les explications devront donc distinguer clairement le niveau officiel départemental du risque météo estimé pour chaque créneau.



### Pourquoi le plancher Météo-France est obligatoire

MeteoVerif agrège des prévisions numériques automatisées et ne dispose d'aucune relecture ni validation par un prévisionniste humain. La concordance de plusieurs modèles ne remplace donc pas une expertise météorologique humaine. À l'inverse, Météo-France indique que ses niveaux de Vigilance sont déterminés de manière collégiale par ses prévisionnistes, qui croisent les modèles, les scénarios et la sensibilité locale des territoires. Le plancher officiel est ainsi une règle de sécurité non négociable, et non un simple indicateur à afficher.

**Conséquence technique :** le niveau de vigilance applicable doit être recherché pour la date locale de chaque heure évaluée. La méthode couvre 24 heures et peut franchir minuit : le niveau d'aujourd'hui ne doit pas être réutilisé automatiquement pour demain. Le client actuel ne lit que le bulletin du jour ; il devra être étendu pour extraire séparément le niveau de demain.

Si le niveau officiel correspondant à la date et au département ne peut pas être déterminé de façon fiable, MeteoVerif ne doit ni supposer le vert ni afficher un niveau de risque numérique qui pourrait être inférieur à la vigilance réelle. Le risque devra être signalé comme **non évaluable faute de référence officielle**, jusqu'à obtention d'une donnée exploitable. Les autres informations météo pourront rester visibles, avec une explication claire.

### Données météo actuellement disponibles

| Source / modèle | Température | Ressenti | Humidité | Vent moyen | Rafales | Pluie | Limite connue |
|---|---:|---:|---:|---:|---:|---:|---|
| AROME HD | Oui | Oui | Oui | Oui | Oui | Horaire + probabilité | Modèle Météo-France distribué par Open-Meteo |
| ARPEGE Europe | Oui | Oui | Oui | Oui | Oui | Horaire + probabilité | Modèle Météo-France distinct d'AROME |
| DWD ICON Europe | Oui | Oui | Oui | Oui | Oui | Horaire + probabilité | Modèle DWD distribué par Open-Meteo |
| UKMO Global | Oui | Oui | Oui | Oui | Oui | Horaire + probabilité | Modèle UK Met Office distribué par Open-Meteo |
| MET Norway / ECMWF HRES | Oui | Non fourni dans l'intégration | Oui | Oui | Oui | Quantité par échéance | Pas de probabilité de pluie dans l'intégration actuelle |
| Infoclimat / GFS | Oui | Non | Oui | Oui | Non fourni | Cumul sur 3 h | Ne pas répartir artificiellement le cumul sur les heures |

Les sources ne doivent pas être comptées comme six votes indépendants sans nuance : AROME et ARPEGE sont deux modèles de Météo-France ; MET Norway distribue ici ECMWF HRES ; Infoclimat fournit GFS avec une granularité de pluie différente. La méthode doit conserver l'identité du modèle et la disponibilité de chaque variable, sans créer de consensus artificiel.

### Phénomènes à intégrer

- **Vent :** évaluer séparément vent moyen et rafales, avec seuils d'inconfort et de risque.
- **Température :** chaleur, froid, température ressentie et durée d'exposition.
- **Pluie :** distinguer pluie faible, moyenne et forte selon l'intensité, le cumul et la durée.
- **Méthode :** s'inspirer des principes de Météo-France et les adapter aux prévisions multi-modèles, sans présenter les estimations de MeteoVerif comme une vigilance officielle.

### Validation avant remplacement

- Définir les seuils chiffrés et les règles de combinaison.
- Tester les règles sur des situations réelles, y compris les désaccords entre modèles, les données manquantes et les vigilances officielles.
- Vérifier que le risque final respecte toujours le plancher Météo-France, sans jamais être inférieur ; l'égalité est autorisée.
- Ne remplacer l'algorithme actuel qu'après validation de l'ensemble des tests.

## Modifications à contrôler lors du test final

### Contrôles à effectuer par l'assistant

- Effectuer la revue complète du code final et vérifier les tests Kotlin/Python, les compilations Debug/Release, l'audit des dépendances et le scan complet des secrets.
- Vérifier les seuils, les combinaisons multi-modèles, les données manquantes et la règle impérative du plancher Météo-France (risque égal ou supérieur, jamais inférieur).
- Vérifier que l'indisponibilité de la vigilance officielle n'est jamais interprétée comme un niveau vert.
- Vérifier que l'ancien algorithme reste inchangé jusqu'à validation et que la nouvelle méthode n'est activée qu'après réussite des tests.

### Contrôles à effectuer par toi sur le téléphone HONOR

- **Résumé :** vérifier l'espacement entre l'état des sources et « En Bref ».
- **Évolution sur 24 h :** vérifier que « Vent / max » est affiché sur deux lignes, sans déformation.
- **À propos :** vérifier le titre « Modèles et sources écartés » et la justification des paragraphes.
- **Vigilance officielle :** vérifier que la vignette et la page ouverte correspondent au département de la ville sélectionnée ; changer de ville pour vérifier le recalcul ; comparer le niveau et la couleur au site officiel ; vérifier le comportement neutre en cas d'indisponibilité.
- **Confort/Risque :** vérifier les deux cartes distinctes, les quatre niveaux numérotés et libellés, les explications, les créneaux d'au moins deux heures et la prise en compte du vent, des rafales, de la température, du ressenti et de la pluie.
- **Plancher Météo-France :** vérifier qu'aucun créneau n'affiche un risque inférieur au niveau officiel applicable ; un risque égal est accepté et un risque supérieur reste possible.

## Dernière Release publiée

- Titre : `MeteoVerif v0.18.5`
- Tag : `v0.18.5`
- Version Android : `0.18.5` — `versionCode 44`
- Installation et test sur le téléphone HONOR confirmés OK.
- [Consulter la Release v0.18.5](https://github.com/shenri52/MeteoVerif/releases/tag/v0.18.5)

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications convenues et effectuer une revue complète du code.
2. Exécuter les tests Kotlin/Python, les compilations Debug/Release, l'audit des dépendances et le scan complet de secrets.
3. Ne fusionner qu'après réussite des contrôles et vérification du diff complet.
4. Vérifier le build signé sur `main`, le certificat attendu et l'identifiant Android inchangé.
5. Fournir le **titre exact** et le **tag exact** de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le titre et le tag fournis.
2. Laisser GitHub Actions joindre automatiquement `MeteoVerif.apk` et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Assistant puis utilisateur**
1. Vérifier la Release, les deux fichiers et la somme SHA-256.
2. Confirmer que l'APK est prêt pour le test sur le téléphone HONOR.
3. Effectuer le test final sur le téléphone après intégration complète ; corriger les éventuels problèmes avant le chantier suivant.
