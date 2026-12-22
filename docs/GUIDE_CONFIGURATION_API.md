# Configuration des sources météo

## Configuration actuelle

L'application ne nécessite aucune clé API, aucun jeton personnel et aucun fichier `secrets.properties`. Il n'y a pas de formulaire de configuration des fournisseurs à remplir.

| Source | Usage | Configuration |
|---|---|---|
| Open-Meteo | AROME France HD et ICON EU | Aucune clé ; coordonnées de la ville envoyées directement |
| Infoclimat | Prévisions GFS | Connecteur intégré ; aucune saisie utilisateur |
| MET Norway | Prévisions | Aucun jeton ; le connecteur utilise un User-Agent identifiant l'application |
| Météo-France / data.gouv.fr | Observations horaires pour la fiabilité | Données ouvertes téléchargées par GitHub Actions ; aucun compte ni secret |

## Données de fiabilité

La collecte centralisée fonctionne par GitHub Actions toutes les six heures, indépendamment de l'ouverture de l'application. Elle utilise le `GITHUB_TOKEN` temporaire fourni automatiquement par GitHub Actions pour publier les archives et statistiques dans le dépôt.

Aucun jeton GitHub personnel n'est nécessaire. Aucun secret fournisseur n'est embarqué dans l'APK, dans le code source ou dans les fichiers de données.

## Consignes de sécurité

- Ne créez pas de fichier `secrets.properties` pour ce projet : il n'est pas utilisé.
- Ne publiez jamais de jeton personnel dans le dépôt, une issue ou un journal d'action.
- Le fichier `.gitignore` conserve volontairement les règles d'exclusion des fichiers locaux de secrets, par précaution pour les développements futurs.
- La clé Android de signature utilisée par GitHub Actions est un secret de publication distinct des clés API météo. Ne la supprimez pas et ne la remplacez pas : les APK déjà installés ne pourraient plus être mis à jour.
- Les workflows doivent conserver les permissions minimales nécessaires. La collecte utilise uniquement les droits de contenu nécessaires à la publication de ses données.
