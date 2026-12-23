# Audit des sources de fiabilité

Dernière révision : 23 décembre 2026.

## Source d'observation retenue : Météo-France / data.gouv.fr

Le collecteur utilise les données climatologiques horaires de Météo-France, distribuées en CSV compressés par département et période. Les relevés sont interprétés en UTC et les indicateurs qualité sont utilisés pour écarter les mesures non exploitables.

- Données horaires : https://www.data.gouv.fr/datasets/donnees-climatologiques-de-base-horaires
- Métadonnées des stations : https://www.data.gouv.fr/datasets/informations-sur-les-stations-meteo-france
- Licence du jeu de données horaires : Licence Ouverte / Open Licence 2.0.

Le collecteur choisit deux stations candidates proches de chaque commune de référence, en examinant les départements voisins dans un rayon maximal de 80 km. Chaumont dispose notamment des candidates CHAUMONT-SEMOUTIERS (52469001) et BOURDONS_SAPC (52061002).

## Méthode de comparaison

- Prévisions centrales : AROME France HD et ICON EU via Open-Meteo, MET Norway / ECMWF.
- Échéances comparées en UTC.
- Délai de prudence : 96 heures après l'échéance.
- Variables : température à 2 m, vitesse moyenne du vent et précipitations horaires lorsque les fenêtres sont compatibles.
- Métriques : MAE, biais, RMSE et nombre d'échantillons.
- Les deux stations candidates sont calculées et archivées séparément.
- Seuil minimal d'affichage : 24 échantillons valides.
- Les moyennes générales sont équilibrées par ville, et non par nombre brut d'observations.

Les données brutes de prévision sont conservées sept jours. Les agrégats mensuels compacts sont conservés à long terme. Les CSV d'observation sont temporaires sur les runners et ne sont pas publiés dans le dépôt. La branche `reliability-data` est la source de vérité pour les archives et le résumé ; le workflow restaure ces fichiers avant chaque collecte.

## Fournisseurs et unités

| Source | Température | Vent | Précipitations |
|---|---|---|---|
| AROME / ICON via Open-Meteo | °C | km/h | mm, cumul horaire |
| Infoclimat GFS | Kelvin convertis en °C | km/h | mm sur 3 h |
| MET Norway / ECMWF | °C | m/s convertis en km/h | mm sur la période annoncée |
| Observations Météo-France | °C | m/s convertis en km/h | RR1 en mm lorsque la fenêtre et la qualité sont valides |

Les cumuls Infoclimat sur trois heures ne sont jamais assimilés à des cumuls horaires. Les fenêtres doivent être identiques pour être comparées.

## Paramètres Infoclimat

Les paramètres `_auth` et `_c` proviennent du lien public de l'API GFS. Ils sont inclus dans l'APK et donc extractibles ; ils ne sont pas un secret de sécurité Android. Leur usage partage le quota du service et Infoclimat peut les révoquer. La décision est de les conserver, de respecter les limites de fréquence et de surveiller les erreurs ou changements de conditions.

## Limites et validations restantes

- Les scores ne sont pas représentatifs après seulement quelques jours ; plusieurs semaines de recul sont nécessaires.
- Les deux stations les plus proches ne sont pas nécessairement les plus représentatives du microclimat : altitude, exposition et environnement doivent être considérés.
- Les précipitations ne sont scorées que lorsque les fenêtres horaires sont complètes et compatibles.
- Les erreurs HTTP, trous de série et valeurs manquantes doivent être surveillés sur plusieurs collectes.
- Les données brutes sont purgées après sept jours ; les agrégats mensuels sont conservés à long terme.
- Les prévisions Open-Meteo AROME et ICON sont sous CC BY 4.0 ; UKMO est sous CC BY-SA 4.0. Infoclimat impose un usage non commercial et des limites de fréquence ; MET Norway exige attribution, identification et cache. Les observations horaires Météo-France sont sous Licence Ouverte 2.0.
- Le code de l'application n'a pas de licence de réutilisation : aucune licence des données météo ne confère de droit sur le code.

Références :
- Open-Meteo : https://open-meteo.com/en/docs
- Infoclimat : https://www.infoclimat.fr/api-previsions-meteo.html
- MET Norway : https://api.met.no/doc/locationforecast/datamodel, https://api.met.no/doc/locationforecast/FAQ, https://api.met.no/doc/TermsOfService et https://api.met.no/doc/License
- Météo-France : https://www.data.gouv.fr/datasets/donnees-climatologiques-de-base-horaires
