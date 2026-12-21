# Fournisseurs météo — vérifications avant intégration

Cette liste est un état de travail, pas une garantie contractuelle. Les conditions, quotas, authentifications et licences doivent être revérifiés au moment de l'intégration.

## Météo-France

- Source française prioritaire, **non encore intégrée**.
- Accès par les API officielles de la plateforme Météo-France.
- Compte et souscription gratuite au produit API concerné à prévoir.
- Les jetons d'accès générés depuis le portail sont temporaires ; le mécanisme de renouvellement doit être étudié pour le produit choisi.
- Le produit doit réellement fournir des prévisions horaires/localisées. L'API Bulletin Vigilance ne répond pas à ce besoin.
- Vérifier quotas, durée des jetons, attribution et conditions de redistribution.
- Ne pas supposer que toutes les données du site public sont disponibles dans l'API choisie.

## Infoclimat

- Source française souhaitée.
- L'API de prévisions automatiques décrite sur la page « API de prévisions météo » fournit des prévisions GFS et un exemple d'URL JSON/XML/CSV contenant un paramètre d'authentification `_auth`.
- Usage raisonnable et non commercial : la page indique moins de 5 000 requêtes par 24 h et moins d'une requête par seconde pour l'ensemble des API de prévisions.
- Respecter les réponses d'état (`request_state`) et les codes d'erreur indiqués.
- Attribution à Infoclimat avec un lien vers le site dans l'application.
- **Connecteur présent dans la branche de développement** : l'utilisateur ouvre la page de prévisions de sa ville, clique sur le lien « API JSON », puis colle l'URL complète de l'API dans Menu > Paramètres. L'application extrait automatiquement le paramètre `_auth` ; il n'est pas nécessaire de le sélectionner ou de le copier séparément. Le paramètre `_c` n'est pas utilisé pour l'authentification.
- L'URL contenant `_auth` est un secret : elle est chiffrée localement avec Android Keystore et ne doit jamais être publiée dans GitHub, une capture ou un message.
- Le connecteur reconstruit la requête pour les coordonnées de la ville sélectionnée ; il ne réutilise pas les coordonnées de la page d'exemple.
- L'adaptateur GFS récupère température à 2 m (conversion Kelvin vers °C), humidité à 2 m, vent moyen à 10 m et précipitations (cumul sur 3 h). Les heures sont converties dans le fuseau de la ville. Les données de pluie sont un cumul sur 3 heures : elles ne doivent pas être comparées directement à une précipitation horaire sans harmonisation.
- Cache local d'une heure et limitation à moins d'une requête par seconde. L'utilisateur doit néanmoins respecter le plafond journalier d'Infoclimat.
- À distinguer de l'API Open Data météo, qui concerne les observations brutes de stations et possède son propre processus de génération de clé. Ne pas confondre la clé Open Data avec l'authentification de l'API de prévisions.
- L'API peut renvoyer HTTP 400 (authentification), 409 (calcul du modèle en cours) ou 509 (quota dépassé) ; l'application affiche un état d'erreur plutôt que de présenter ces réponses comme des prévisions.

## MET Norway

- API Locationforecast publique sans clé API.
- Les requêtes doivent contenir un User-Agent unique et identifiable ; les User-Agent génériques peuvent recevoir HTTP 403.
- Respecter les règles de cache et de fréquence. Pour les lieux hors zone nordique, ne pas répéter une requête identique plus souvent que toutes les trois heures.
- **Intégré dans la version de test 0.5.0** : prévisions horaires, température, humidité, vent et précipitations lorsqu'elles sont disponibles ; conversion du vent de m/s vers km/h ; cache local de trois heures.
- L'User-Agent contient le nom de l'application et l'URL du dépôt comme identifiant.
- Vérifier les données et modèles réellement proposés pour les coordonnées de la ville et afficher l'attribution requise.

## Open-Meteo

- API utilisable gratuitement sans clé pour les usages non commerciaux prévus par ses conditions.
- Respecter les limites et conditions de l'offre gratuite.
- Attribuer correctement les données selon CC BY 4.0, avec un lien vers Open-Meteo.
- Choisir un modèle explicitement identifié (par exemple ECMWF) pour éviter les doublons de modèles.
- Vérifier les conditions propres aux données et modèles exposés.

## Règles de sélection

Une source ne sera activée que si :

1. L'accès est gratuit pour l'usage prévu.
2. Les conditions autorisent l'utilisation dans une application Android distribuée publiquement.
3. Les quotas sont compatibles avec une actualisation à l'ouverture et manuelle.
4. Les obligations d'attribution et de conservation sont comprises.
5. Les identifiants éventuels peuvent être fournis par chaque utilisateur sans secret partagé dans l'APK.
6. Le mécanisme de renouvellement des jetons, s'il y en a, est adapté à une application Android sans serveur personnel.

Si un fournisseur change ses conditions ou impose un paiement, son adaptateur pourra être désactivé sans affecter les autres sources.
