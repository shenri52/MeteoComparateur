# Fournisseurs météo — état actuel

Ce document décrit les sources réellement utilisées par l'application et par la collecte de fiabilité. Les conditions, quotas et licences doivent être revérifiés si un fournisseur change son service.

## Météo-France

- **Prévisions de l'application :** modèle AROME HD fourni par Open-Meteo. Aucun compte Météo-France ni jeton n'est requis.
- **Observations de fiabilité :** données climatologiques horaires ouvertes publiées sur data.gouv.fr, téléchargées par GitHub Actions.
- Les CSV horaires sont traités temporairement pendant la collecte ; ils ne sont pas ajoutés au dépôt.
- Les indicateurs qualité des observations sont utilisés avant le calcul des scores.

## Infoclimat

- Prévisions GFS via l'API JSON de prévisions automatiques.
- Les paramètres d'accès publics de l'exemple fourni par Infoclimat sont intégrés au connecteur ; l'utilisateur n'a rien à copier ni à saisir.
- L'application adapte les coordonnées à la ville sélectionnée et conserve les unités/fenêtres de données de la source.
- La pluie Infoclimat est un cumul sur trois heures : elle n'est jamais comparée directement à une pluie horaire sans harmonisation des fenêtres.
- Respecter les limites publiées par Infoclimat, notamment le plafond journalier et la fréquence de requêtes.
- L'API Open Data d'observations Infoclimat est un service distinct et n'est pas utilisé pour la fiabilité centralisée.

## MET Norway

- API Locationforecast publique sans clé API.
- Les requêtes contiennent un User-Agent identifiant l'application et le dépôt.
- Le vent fourni en m/s est converti en km/h.
- Les précipitations ne sont utilisées que lorsque la période fournie est compatible avec l'affichage ou le calcul.
- Respecter les règles de cache et de fréquence publiées par MET Norway.

## Open-Meteo

- Fournit AROME France HD et ICON EU pour l'application et la collecte centralisée.
- Aucun jeton ni compte n'est nécessaire pour l'usage non commercial prévu, sous réserve du respect des conditions de l'offre gratuite.
- Les unités et les fuseaux horaires doivent être demandés explicitement lorsque le collecteur compare des séries.
- Attribuer correctement les données selon les conditions Open-Meteo.

## Identifiants et sécurité

Aucun secret fournisseur ou jeton personnel n'est nécessaire dans la version actuelle. Aucun fichier `secrets.properties` n'est utilisé. La collecte GitHub Actions utilise le `GITHUB_TOKEN` temporaire fourni par GitHub pour publier les données dans le dépôt.

La clé Android de signature conservée dans GitHub Actions est un secret technique distinct : elle doit être protégée et conservée pour permettre les mises à jour des APK déjà installés.

## Règles de sélection

Une source reste activée si :
1. l'accès est gratuit pour l'usage prévu ;
2. les conditions autorisent l'utilisation dans l'application ;
3. les quotas sont compatibles avec la fréquence d'actualisation ;
4. les obligations d'attribution et de conservation sont respectées ;
5. les unités, échéances et fenêtres de cumul sont documentées.

Si un fournisseur change ses conditions ou impose un paiement, son adaptateur pourra être désactivé sans affecter les autres sources.
