# Fournisseurs météo — vérifications avant intégration

Cette liste est un état de travail, pas une garantie contractuelle. Les conditions, quotas, authentifications et licences doivent être revérifiés au moment de l'intégration.

## Météo-France

- Source française prioritaire.
- Accès par les API officielles de la plateforme Météo-France.
- Compte et souscription gratuite à l'API concernée à prévoir selon le produit.
- Jeton d'accès à gérer sans l'inclure dans le dépôt.
- Vérifier les produits disponibles, quotas, durée des jetons, attribution et conditions de redistribution.
- Ne pas supposer que toutes les données du site public sont disponibles dans l'API choisie.

## Infoclimat

- Source française souhaitée.
- Une API de prévisions est documentée ; une clé gratuite peut être nécessaire.
- Vérifier les conditions d'accès effectives, les quotas, le périmètre des prévisions, l'attribution et les usages autorisés.
- Respecter strictement les limites documentées.
- Ne pas utiliser de scraping du site en remplacement de l'API.

## MET Norway

- API publique sans clé API dans le cadre de ses conditions.
- Identifier correctement l'application avec un User-Agent distinctif et un contact approprié.
- Respecter les règles de fréquence, de cache et d'attribution.
- Vérifier les données et modèles réellement proposés pour les coordonnées de la ville.

## Open-Meteo

- API utilisable gratuitement sans clé pour les usages personnels/non commerciaux prévus par ses conditions.
- Respecter les limites et conditions de l'offre gratuite.
- Attribuer correctement les données.
- Choisir un modèle explicitement identifié (par exemple ECMWF) pour éviter les doublons de modèles.
- Vérifier les conditions propres aux données et modèles exposés.

## Règles de sélection

Une source ne sera activée que si :

1. L'accès est gratuit pour l'usage prévu.
2. Les conditions autorisent l'utilisation dans une application Android distribuée publiquement.
3. Les quotas sont compatibles avec une actualisation à l'ouverture et manuelle.
4. Les obligations d'attribution et de conservation sont comprises.
5. Les identifiants éventuels peuvent être fournis par chaque utilisateur sans secret partagé dans l'APK.

Si un fournisseur change ses conditions ou impose un paiement, son adaptateur pourra être désactivé sans affecter les autres sources.
