# Guide utilisateur — créer et configurer les accès météo

Ce guide explique comment préparer les accès gratuits nécessaires aux fournisseurs de MeteoComparateur. Il est destiné aux personnes qui installent l'application ou qui compilent leur propre copie du projet.

> **Règle du projet :** aucun abonnement payant, aucune clé payante et aucun service payant ne doivent être nécessaires. Si un fournisseur modifie ses conditions et rend l'accès payant pour notre usage, son intégration sera suspendue.

Les écrans des portails peuvent évoluer. Les étapes ci-dessous seront vérifiées et actualisées au fil du développement. Ne communiquez jamais vos identifiants à un tiers et ne les publiez jamais dans une issue GitHub.

## Avant de commencer

- Utiliser une adresse e-mail valide pour les portails qui demandent un compte.
- Vérifier que le produit/API choisi est bien gratuit et adapté aux prévisions horaires.
- Lire les quotas et conditions d'utilisation affichés par le fournisseur.
- Ne pas confondre une clé API, un identifiant d'application et un jeton d'accès temporaire : ils ne sont pas interchangeables.
- Dans l'application finale, saisir les identifiants dans **Paramètres → Sources météo**. Ne pas les mettre dans le dépôt GitHub.

## 1. Open-Meteo — aucune clé nécessaire

**Pour notre usage prévu :** API gratuite sans clé pour une utilisation non commerciale. C'est la source la plus simple à activer.

1. Ouvrir la [documentation Open-Meteo](https://open-meteo.com/en/docs).
2. Aucune création de compte ni clé API n'est nécessaire pour l'API gratuite non commerciale.
3. L'application transmettra les coordonnées de la ville et les variables météo demandées.
4. L'application affichera l'attribution Open-Meteo et les informations de modèle.

**Limites et conditions à respecter :**
- Usage non commercial uniquement pour l'offre gratuite.
- Respecter les quotas indiqués dans les [conditions d'utilisation](https://open-meteo.com/en/terms).
- Attribution des données selon CC BY 4.0, avec un lien vers Open-Meteo.
- L'offre gratuite peut être limitée ou bloquée en cas d'utilisation abusive.

**Dans l'application :** aucune saisie à effectuer.

Liens :
- [Documentation API](https://open-meteo.com/en/docs)
- [Conditions d'utilisation](https://open-meteo.com/en/terms)

## 2. MET Norway — aucun jeton, mais un User-Agent identifiable

MET Norway ne demande pas de clé API pour Locationforecast. En revanche, les requêtes doivent identifier clairement l'application avec un en-tête HTTP `User-Agent` personnalisé. Les User-Agent génériques comme `okhttp` ou `Dalvik` peuvent être refusés.

1. Consulter la [documentation Locationforecast](https://api.met.no/weatherapi/locationforecast/2.0/documentation).
2. Lire les consignes d'identification dans la section **Authentication** et le [HOWTO officiel](https://api.met.no/doc/locationforecast/HowTO).
3. L'application utilisera un User-Agent qui identifie MeteoComparateur et fournit un moyen de contact du projet, par exemple l'URL de son dépôt GitHub et une adresse de contact dédiée au projet.
4. Aucun secret ou jeton n'est à générer ni à saisir.

**À retenir :**
- Le User-Agent ne doit pas être fictif ni générique.
- Respecter les règles de cache et de fréquence. Pour les lieux hors zone nordique, la documentation indique de ne pas répéter une requête identique plus souvent que toutes les trois heures.
- Afficher l'attribution MET Norway selon ses conditions.

**Dans l'application :** aucune saisie à effectuer. Le User-Agent sera défini dans le code.

Liens :
- [Documentation Locationforecast](https://api.met.no/weatherapi/locationforecast/2.0/documentation)
- [HOWTO officiel](https://api.met.no/doc/locationforecast/HowTO)

## 3. Infoclimat — récupérer le lien API JSON de prévisions

Infoclimat propose une API de prévisions automatiques fondée sur le modèle GFS. La page de prévisions présente les données et génère un exemple d'URL contenant un paramètre d'authentification `_auth`.

**Attention :** l'API de prévisions et l'API « Open Data météo » d'Infoclimat sont deux services différents. L'Open Data concerne les observations brutes de stations météo ; ce n'est pas la source des prévisions horaires de notre comparateur.

Étapes à suivre :

1. Ouvrir la [page Infoclimat consacrée à l'API de prévisions](https://www.infoclimat.fr/api-previsions-meteo.html) pour la ville souhaitée.
2. Descendre jusqu'à « Méthode personnalisée : données de prévisions météo à 7 jours en JSON, XML, CSV ».
3. Sur la ligne « API JSON », cliquer sur « lien ». Le navigateur affiche alors le document JSON.
4. Revenir à la page précédente, puis faire un clic droit sur « lien » et choisir « Copier l'adresse du lien » (sur mobile, appui long puis « Copier le lien »). Il faut copier l'URL du lien API JSON, pas le contenu du JSON affiché.
5. Dans MeteoComparateur, ouvrir Menu > Paramètres > Infoclimat et coller l'URL complète dans le champ prévu. L'application extrait automatiquement le paramètre `_auth` et utilisera les coordonnées de la ville actuellement sélectionnée. Il n'est pas nécessaire de recopier `_auth` séparément.
6. Enregistrer. L'URL complète contient un secret d'accès : ne la partagez pas, ne la publiez pas et ne l'incluez jamais dans une capture d'écran.
7. Respecter les conditions d'utilisation et conserver l'attribution Infoclimat dans l'application.

**Limites publiées pour l'API de prévisions :**
- Usage raisonnable et non commercial.
- Moins de 5 000 requêtes sur 24 heures.
- Moins d'une requête par seconde pour l'ensemble des API de prévisions.
- Le dépassement peut entraîner un blocage automatique (la page indique notamment une réponse HTTP 509).
- Vérifier le champ `request_state` dans la réponse avant de traiter les prévisions.

La clé / valeur `_auth` ne doit pas être publiée dans une capture d'écran, un ticket ou un dépôt GitHub.

**À ne pas confondre :** pour l'API [Open Data météo](https://www.infoclimat.fr/opendata/index.php), qui donne accès à des observations de stations, Infoclimat demande aussi une clé d'API obtenue depuis un compte. Cette clé d'Open Data n'est pas automatiquement la même chose que l'authentification de l'API de prévisions GFS.

Liens :
- [API de prévisions Infoclimat](https://www.infoclimat.fr/api-previsions-meteo.html)
- [Open Data météo — observations de stations](https://www.infoclimat.fr/opendata/index.php)

## 4. Météo-France — compte, souscription gratuite et authentification

Météo-France utilise son portail officiel. La création d'un compte est gratuite et il faut souscrire gratuitement au produit API souhaité. Les conditions, quotas et modes d'authentification dépendent du produit choisi.

1. Ouvrir le [portail officiel des API Météo-France](https://portail-api.meteofrance.fr/).
2. Créer un compte avec une adresse e-mail valide, puis confirmer l'inscription.
3. Se connecter et parcourir le catalogue des API.
4. Repérer un produit qui fournit réellement les **prévisions météorologiques horaires/localisées** nécessaires à l'application.
5. Lire sa documentation, ses quotas et ses conditions. Vérifier que la souscription est bien indiquée comme gratuite.
6. Souscrire au produit gratuitement.
7. Ouvrir la page d'utilisation de cette API et suivre les indications **Generate Token** / génération de jeton.
8. Tester une requête depuis le mode découverte du portail avant de configurer l'application.

**Important sur les jetons :**
- Le jeton d'accès généré est temporaire (la documentation donne l'exemple d'une durée d'une heure).
- Il ne faut donc pas supposer qu'un jeton temporaire collé une seule fois dans l'application suffira durablement.
- Avant l'intégration, nous déterminerons le mécanisme officiel adapté au produit choisi pour renouveler les jetons. Si le portail fournit des identifiants d'application / une méthode de renouvellement, l'application devra les gérer localement de manière protégée.
- Ne jamais communiquer le mot de passe du portail à l'application.
- Ne jamais coller un jeton dans GitHub, une capture publique ou un message.

**Attention au choix du produit :** l'API Bulletin Vigilance concerne les niveaux de vigilance départementaux ; elle ne remplace pas une API de prévisions horaires. Ne souscrivez pas à ce produit dans le seul but d'obtenir les températures heure par heure.

Liens :
- [Portail API Météo-France](https://portail-api.meteofrance.fr/)
- [Guide officiel de démarrage](https://confluence-meteofrance.atlassian.net/wiki/spaces/OpenDataMeteoFrance/pages/1447788546/)
- [Documentation officielle des API](https://confluence-meteofrance.atlassian.net/wiki/spaces/OpenDataMeteoFrance/pages/853737487/)

## Saisir les accès dans l'application

Pour les fournisseurs qui demandent un identifiant :

1. Ouvrir **Menu → Paramètres**.
2. Choisir le fournisseur concerné.
3. Pour Infoclimat, coller l'URL complète « API JSON » ; pour les autres sources, saisir uniquement l'identifiant explicitement demandé lorsque leur connecteur sera disponible.
4. Enregistrer.

L'application ne demandera jamais le mot de passe du compte personnel du fournisseur.

Les identifiants seront stockés localement sur le téléphone, protégés par les mécanismes de sécurité Android. Ils ne seront pas synchronisés avec GitHub et ne seront pas partagés avec les autres utilisateurs.

## Dépannage

| Message / situation | Vérification |
|---|---|
| Accès refusé / HTTP 401 | Clé ou jeton incorrect/expiré ; vérifier la configuration et renouveler si nécessaire. |
| HTTP 403 | Produit non souscrit, droits insuffisants ou User-Agent MET Norway absent/invalide. |
| HTTP 429 | Quota ou fréquence dépassé ; attendre avant de réessayer. |
| HTTP 509 Infoclimat | Limite de bande passante / usage raisonnable dépassé ; réduire les requêtes et attendre le rétablissement de l'accès. |
| Aucune prévision disponible | Vérifier les coordonnées, le produit et l'état du service. |
| Une seule source échoue | Les autres fournisseurs doivent continuer à fonctionner indépendamment. |

## Sécurité : règles à respecter

- Ne jamais publier une clé, un jeton, un mot de passe ou une URL contenant un paramètre d'authentification.
- Ne jamais envoyer une capture d'écran montrant un secret.
- Ne jamais committer de fichier local de configuration contenant des identifiants.
- En cas de fuite, révoquer ou régénérer l'identifiant depuis le portail du fournisseur.
- Une clé incluse dans une APK distribuée à tous les utilisateurs peut être extraite. Chaque utilisateur doit donc utiliser ses propres accès lorsque le fournisseur l'exige.

## Dernière vérification avant activation d'un fournisseur

Les portails et les offres peuvent changer. Avant de rendre un fournisseur activable dans une version publiée, le projet doit revérifier :
- que le service est toujours gratuit pour un usage non commercial ;
- que la réutilisation dans une application Android publique est autorisée ;
- les quotas, la fréquence et les règles de cache ;
- les exigences d'attribution ;
- le mécanisme d'authentification et de renouvellement des jetons.
