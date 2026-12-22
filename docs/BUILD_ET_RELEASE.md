# Compilation et publication Android

## Workflows GitHub Actions

- `.github/workflows/build-apk.yml` compile les APK Debug et Release sur les changements Android, les Pull Requests et les lancements manuels. Les artefacts sont conservés 14 jours. Les Pull Requests utilisent une clé temporaire ; seuls les builds de confiance restaurent la clé persistante.
- `.github/workflows/release-apk.yml` se déclenche sur un tag `v*`, compile l'APK Release, vérifie le paquet et le certificat, calcule le SHA-256 et publie l'APK dans une Release GitHub. Les tags `v*` sont désormais protégés contre la modification et la suppression.
- Les workflows historiques de publication 0.14.2, 0.14.4, 0.14.5 et 0.14.6 ont été retirés de `.github/workflows` pour empêcher leur réexécution accidentelle. Les Releases déjà publiées restent disponibles.

Le nom du fichier APK reste constant (`MeteoComparateur.apk`) pour faciliter les remplacements et installations ; le numéro de version est porté par l'application et le tag GitHub. Toutes les actions GitHub référencées sont épinglées sur des SHA complets et immuables. Les anciens workflows de publication spécifiques aux versions 0.14.2, 0.14.4, 0.14.5 et 0.14.6 sont retirés du répertoire exécutable ; seul le workflow générique `release-apk.yml` reste disponible pour les prochaines versions.

## Identité et signature

Identifiant de paquet Release personnel : `fr.meteocomparateur.debug`.

Les variantes Debug et Release utilisent le même certificat de signature persistant de CI. Son empreinte SHA-256 actuelle est :

```
6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38
```

La clé est conservée dans le cache GitHub Actions et maintenue par `signing-key-keepalive.yml`. Le cache de signature n'est plus restauré pour les événements `pull_request` : ces builds utilisent une clé temporaire et leur APK ne peut pas mettre à jour l'installation habituelle. Les builds échouent volontairement si elle est absente : aucune nouvelle clé n'est générée automatiquement. Ne jamais supprimer, régénérer ou remplacer cette clé après distribution.

Cette signature est destinée à l'installation directe et aux mises à jour personnelles, pas au Google Play Store.

## Migration historique

L'ancienne version 0.13.3 avait un certificat différent. La première installation de la chaîne de signature persistante a donc nécessité une désinstallation unique. L'utilisateur confirme que la mise à jour de 0.13.1 vers 0.14.2 a ensuite fonctionné sans désinstallation. Les versions 0.14.2 et suivantes doivent conserver le même identifiant et le même certificat.

## Publier une version

La publication est pilotée directement depuis GitHub Actions : le workflow de Release compile l'APK depuis le commit/version ciblé, vérifie le numéro de version, l'identifiant de paquet et le certificat, calcule le SHA-256, puis crée la Release avec `MeteoComparateur.apk`. Aucune manipulation locale du dépôt n'est nécessaire.

Les Releases `v0.14.2` et `v0.14.3` sont publiées. La Release `v0.14.4` a été publiée automatiquement après fusion dans `main` : https://github.com/shenri52/MeteoComparateur/releases/tag/v0.14.4. Le workflow de publication a vérifié versionName 0.14.4, versionCode 21, identifiant `fr.meteocomparateur.debug` et certificat SHA-256 persistant `6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38`, puis a publié `MeteoComparateur.apk` et `SHA256SUMS.txt` (run 51031781803). Le test de mise à jour depuis la 0.14.3 sur téléphone reste à faire.

## Mise à jour intégrée

L'application vérifie automatiquement la dernière Release au lancement, au plus une fois par semaine ; un contrôle manuel reste disponible depuis À propos. Elle utilise l'API GitHub. Si une version plus récente est disponible, l'utilisateur peut lancer le téléchargement de l'APK. DownloadManager conserve le fichier dans l'espace externe privé de l'application et affiche la progression dans les notifications. À la fin, l'application ouvre l'installateur Android.

Android peut demander l'autorisation « Installer des applications inconnues » pour Météo Comparateur. L'utilisateur doit l'accorder ; l'application ne contourne pas cette protection. La mise à jour ne peut fonctionner que si le nouvel APK conserve le même identifiant de paquet et le même certificat.

La fonction est intégrée depuis la 0.14.3. Le scénario de mise à jour 0.14.3 vers 0.14.4 a été testé avec succès sur le téléphone, avec conservation du même identifiant de paquet et du même certificat. Le nettoyage des anciens APK et la vérification SHA-256/certificat doivent encore être validés sur le HONOR avec la prochaine version publiée.


## État de la migration de signature — décembre 2026

La version publiée 0.14.6 utilise encore l'ancien certificat Android debug. La nouvelle clé de publication dédiée a été créée localement ; son empreinte SHA-256 est `9c7db8b25984308c3b50898a3ac51d3aa4cacff375f9801b26890a52172c1757`. Les quatre secrets de dépôt GitHub ont été configurés par le propriétaire. La migration Gradle/workflows a été fusionnée dans `main` via la PR #21. Le build de confiance sur `main` doit encore être exécuté manuellement pour confirmer l'accès aux secrets et le certificat des deux APK.

Les compilations de Pull Request et des branches autres que `main` utilisent une clé temporaire jetable. Les compilations de confiance sur `main` et les publications de tags utilisent les secrets de dépôt. La compilation de PR #21 (#279) a réussi avec la clé temporaire ; elle ne valide pas encore les secrets de publication. Le workflow de publication vérifie que le commit du tag appartient à l'historique de `main`, puis contrôle l'empreinte du keystore et de l'APK avant toute publication.

Ne pas publier la version 0.14.7 avant la réussite d'une compilation signée avec la nouvelle clé et la préparation de la transition sur téléphone. La transition impose une désinstallation unique. L'APK de transition doit être conservé dans le dossier public Téléchargements avant la désinstallation, car les données privées de l'application seront supprimées.

## Vérification de l'APK téléchargé

Avant d'ouvrir l'installateur Android, l'application compare le SHA-256 du fichier téléchargé au champ `digest` fourni par l'API GitHub pour l'asset APK. Elle vérifie ensuite que le paquet est bien `fr.meteocomparateur.debug` et que son certificat correspond à l'empreinte attendue intégrée dans l'application. Le fichier `SHA256SUMS.txt` reste disponible dans la Release pour un contrôle manuel indépendant. L'empreinte de certificat intégrée devra être remplacée lors de la migration vers la nouvelle clé de publication.


## État au 22 décembre 2026

La version publiée la plus récente reste **0.14.6**. La version 0.14.7 (versionCode 24) est préparée dans le code, mais n'a pas été publiée. La publication est suspendue jusqu'à la migration de signature, qui doit être préparée avec un keystore dédié, des Secrets GitHub et une sauvegarde hors ligne vérifiée.

Depuis le code préparé pour la 0.14.7, l'application :
- récupère le SHA-256 depuis le champ `digest` de l'asset APK dans l'API GitHub ;
- calcule le SHA-256 du fichier téléchargé et le compare avant toute ouverture de l'installateur ;
- vérifie ensuite l'identifiant du paquet et le certificat Android attendu ;
- refuse la mise à jour si l'empreinte SHA-256 est absente ou invalide.

Le contrôle de compilation Debug de cette modification a réussi (run Actions 51069793000). La validation sur téléphone reste nécessaire. Les règles GitHub « Protection de main » et « Protection des versions publiées » sont actifs.
