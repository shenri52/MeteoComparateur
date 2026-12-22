# Compilation et publication Android

## Workflows GitHub Actions

- `.github/workflows/build-apk.yml` compile les APK Debug et Release personnelles sur les changements Android, les Pull Requests et les lancements manuels. Les artefacts sont conservés 14 jours.
- `.github/workflows/release-apk.yml` se déclenche sur un tag `v*`, compile l'APK Release, vérifie le paquet et le certificat, calcule le SHA-256 et publie l'APK dans une Release GitHub.

Le nom du fichier APK reste constant (`MeteoComparateur.apk`) pour faciliter les remplacements et installations ; le numéro de version est porté par l'application et le tag GitHub.

## Identité et signature

Identifiant de paquet Release personnel : `fr.meteocomparateur.debug`.

Les variantes Debug et Release utilisent le même certificat de signature persistant de CI. Son empreinte SHA-256 actuelle est :

```
6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38
```

La clé est conservée dans le cache GitHub Actions et maintenue par `signing-key-keepalive.yml`. Les builds échouent volontairement si elle est absente : aucune nouvelle clé n'est générée automatiquement. Ne jamais supprimer, régénérer ou remplacer cette clé après distribution.

Cette signature est destinée à l'installation directe et aux mises à jour personnelles, pas au Google Play Store.

## Migration historique

L'ancienne version 0.13.3 avait un certificat différent. La première installation de la chaîne de signature persistante a donc nécessité une désinstallation unique. L'utilisateur confirme que la mise à jour de 0.13.1 vers 0.14.2 a ensuite fonctionné sans désinstallation. Les versions 0.14.2 et suivantes doivent conserver le même identifiant et le même certificat.

## Publier une version

Après validation et fusion dans `main`, créer et pousser le tag correspondant à la version :

```powershell
git checkout main
git pull
git tag v0.14.3
git push origin v0.14.3
```

Le workflow Release compile alors l'APK et l'attache à la Release. Pour publier ou reconstituer la Release 0.14.2, utiliser le commit exact de la version 0.14.2 et le tag `v0.14.2`, sans pointer ce tag vers le code 0.14.3.

## Mise à jour intégrée

L'application vérifie automatiquement la dernière Release au lancement, au plus une fois par jour ; un contrôle manuel reste disponible depuis À propos. Elle utilise l'API GitHub. Si une version plus récente est disponible, l'utilisateur peut lancer le téléchargement de l'APK. DownloadManager conserve le fichier dans l'espace externe privé de l'application et affiche la progression dans les notifications. À la fin, l'application ouvre l'installateur Android.

Android peut demander l'autorisation « Installer des applications inconnues » pour Météo Comparateur. L'utilisateur doit l'accorder ; l'application ne contourne pas cette protection. La mise à jour ne peut fonctionner que si le nouvel APK conserve le même identifiant de paquet et le même certificat.

La fonction est intégrée dans la branche 0.14.3 mais reste à tester sur téléphone, notamment le scénario 0.14.2 vers 0.14.3.
