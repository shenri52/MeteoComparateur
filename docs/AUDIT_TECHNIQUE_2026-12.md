# Audit technique — sécurité, stockage et dépendances

Dernière révision : 23 décembre 2026.  
Périmètre : code Android, workflows GitHub Actions, mise à jour intégrée, clients réseau et documentation. Audit statique ; les validations CI et les tests sur téléphone restent nécessaires.

## 1. Permissions et données Android

Le manifeste déclare uniquement :
- `INTERNET` pour les fournisseurs météo, la recherche de villes et les Releases GitHub ;
- `ACCESS_COARSE_LOCATION` pour la fonction « Ma position », à la demande ;
- `REQUEST_INSTALL_PACKAGES` pour ouvrir l'installateur Android après accord de l'utilisateur.

La localisation n'est pas suivie en arrière-plan. Les préférences sont privées à l'application et `android:allowBackup="false"` est défini. Le trafic HTTP en clair est désactivé.

## 2. Mise à jour Android — contrôle de l'APK

La version précédente vérifiait une copie privée, puis transmettait à Android l'URI du fichier public de Téléchargements. Cela créait une fenêtre théorique de remplacement entre la vérification et la lecture par l'installateur.

Correction préparée dans la PR de la version 0.16.2 :
- copier l'APK DownloadManager vers `cacheDir/updates/` ;
- limiter la copie à 150 Mio ;
- vérifier sur cette copie le SHA-256 fourni par GitHub, l'identifiant de paquet et le certificat épinglé ;
- transmettre à Android uniquement un URI FileProvider pointant vers cette copie privée ;
- limiter FileProvider au sous-dossier `updates/`, avec `exported=false` et autorisation de lecture accordée uniquement à l'installateur ;
- supprimer la copie privée après confirmation de l'installation.

L'installation reste soumise à l'autorisation Android et à la confirmation de l'utilisateur.

## 3. Secrets de signature

Le workflow de publication décodait le keystore dans le runner et exportait les mots de passe via `GITHUB_ENV`. Ces valeurs restaient donc accessibles aux étapes ultérieures, notamment aux actions tierces de configuration Gradle et de création de Release.

Correction préparée :
- le chemin temporaire du keystore est le seul élément non secret nécessaire entre étapes ;
- les mots de passe ne sont plus ajoutés à `GITHUB_ENV` ;
- le mot de passe du keystore est injecté uniquement dans les étapes shell de décodage/validation et de compilation ; le mot de passe de la clé privée uniquement dans l'étape de compilation ;
- les actions tierces `setup-gradle` et `action-gh-release` ne reçoivent pas ces secrets.

Les actions tierces restent épinglées sur des SHA complets. La clé de signature actuelle doit être conservée.

## 4. Réponses réseau bornées

Les réponses HTTP étaient lues avec `readText()` sans limite explicite. Une réponse anormalement volumineuse pouvait épuiser la mémoire, notamment pour le résumé public de fiabilité.

Correction préparée :
- ajout de `BoundedIo`, qui refuse toute lecture dépassant la limite fixée ;
- résumé de fiabilité et métadonnées GitHub : 2 Mio maximum ;
- recherche de villes : 2 Mio maximum ;
- réponses Open-Meteo, Infoclimat et MET Norway : 4 Mio maximum ;
- copie de l'APK téléchargé : 150 Mio maximum ;
- tests unitaires pour les réponses dans la limite et au-delà.

Un dépassement provoque une erreur de récupération ; le contenu n'est pas transmis au parseur JSON.

## 5. Paramètres Infoclimat

Les paramètres `_auth` et `_c` proviennent du lien public de l'API GFS utilisé par le client. Ils sont visibles dans l'APK et ne protègent pas l'accès au téléphone. Les retirer casserait l'accès actuel ; les masquer dans le code ou l'APK ne les rendrait pas secrets.

Décision : les conserver, documenter leur caractère extractible et surveiller les réponses, les limites d'utilisation et la disponibilité du fournisseur. Le risque porte sur le quota partagé et une éventuelle révocation par Infoclimat, pas sur la sécurité du téléphone.

## 6. Dépendances et workflows

- Android Gradle Plugin : 8.13.2 ; Gradle : 8.13 ; Kotlin : 2.0.21 ; Java : 17 ; compile/target SDK : 35 ; min SDK : 26.
- AndroidX Core est ajouté pour utiliser le composant officiel FileProvider.
- Les actions GitHub sont épinglées sur des SHA complets.
- Les PR utilisent une clé de signature temporaire et n'accèdent pas aux secrets de publication.
- Le nettoyage des journaux Actions conserve 14 jours et au moins deux exécutions par workflow.
- La revue périodique des dépendances et permissions s'exécute automatiquement chaque semaine.

Les contrôles CI ciblés ne remplacent pas une analyse exhaustive de toutes les dépendances transitives et de tout l'historique Git.

## 7. Secrets et historique Git

Une recherche ciblée de signatures courantes dans les fichiers indexés n'a pas retourné de résultat. Cela ne constitue pas un scan exhaustif de l'historique Git.

Le scan complet de l'historique est volontairement reporté à la vérification de sécurité finale, après achèvement de toutes les autres tâches de la feuille de route. Ne pas le relancer avant cette étape. Aucune valeur des secrets de signature ne doit être ajoutée au dépôt. Si un secret était découvert, il faudrait le révoquer/renouveler avant d'envisager toute réécriture historique.

## 8. Licence du code

Le propriétaire a décidé de ne publier aucune licence générale de réutilisation pour le code de l'application. Le dépôt ne contient donc pas de fichier `LICENSE` ; le code reste protégé par le droit d'auteur. Comme le dépôt reste public, les conditions GitHub autorisent néanmoins les autres utilisateurs à consulter et à forker le dépôt sur GitHub. Cette permission liée au service GitHub ne vaut pas autorisation générale de reprendre le code dans un autre projet ou de le redistribuer hors GitHub. Cette décision ne modifie pas les licences et conditions propres aux données météo ni celles des bibliothèques tierces, qui restent applicables aux éléments concernés.

## 9. Validations restantes

- CI de la PR 0.16.2 : compilation Android et revue périodique des dépendances/permissions réussies sur le commit contrôlé.
- Test sur HONOR : mise à jour intégrée, autorisation Android, lecture de l'APK vérifié et suppression des fichiers après installation réussie.
- Vérification des collectes et de la purge des archives de fiabilité.
- Scan complet de l'historique Git uniquement à la fin de la feuille de route.
