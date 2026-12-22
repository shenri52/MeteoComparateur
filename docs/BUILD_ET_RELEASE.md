# Compilation et publication Android

## Workflows GitHub Actions

Deux workflows sont utilisés :

- `.github/workflows/build-apk.yml` : compile les APK Debug et Release personnelles sur les changements Android, les Pull Requests et les lancements manuels. Les deux fichiers sont conservés comme artefacts GitHub pendant 14 jours.
- `.github/workflows/release-apk.yml` : se déclenche lorsqu'un tag commençant par `v` est poussé. Il compile l'APK Release, vérifie le paquet et la signature, calcule le SHA-256 du fichier et crée une Release GitHub.

## Identité de l'application

L'identifiant de paquet utilisé pour l'installation directe est :

```
fr.meteocomparateur.debug
```

Les variantes Debug et Release personnelles conservent volontairement le même identifiant de paquet. Elles sont signées avec la même clé persistante conservée dans le cache GitHub Actions. Le workflow `signing-key-keepalive.yml` restaure cette clé tous les cinq jours pour éviter son expiration par inactivité. Les workflows de build et de Release échouent volontairement si la clé est absente : ils ne génèrent jamais une nouvelle clé automatiquement, afin d'éviter une rotation silencieuse du certificat.

L'empreinte SHA-256 du certificat actuellement utilisé est :

```
87845e7a0c6a59818b74ea504db9150fee04b524e8926bbd6119a62e59f38f93
```

Le workflow vérifie automatiquement que les deux APK ont le même identifiant de paquet et la même empreinte de certificat. Ne jamais supprimer, régénérer ou remplacer la clé persistante : cela empêcherait Android de reconnaître les mises à jour ultérieures.

Cette méthode est adaptée à une distribution personnelle par APK. Elle n'est pas destinée à une publication Google Play.

## Migration de l'ancienne version

La version 0.13.3 distribuée précédemment avait le certificat SHA-256 :

```
75b5cbcb1f873afc87e32bf92419b38895c4c797052229a082fc814692e52d2b
```

La version 0.14.0 utilise un certificat différent. Android interdit une mise à jour par-dessus une application signée par un autre certificat. Il faut donc désinstaller une seule fois l'ancienne 0.13.3 avant d'installer 0.14.0. Les versions suivantes pourront se mettre à jour par-dessus, à condition de conserver l'identifiant et le certificat actuels.

## Construire une version

Le workflow de compilation produit :
- `debug/MeteoComparateur.apk` : APK de développement ;
- `release/MeteoComparateur-0.14.0.apk` : APK personnelle Release, sans suffixe de version dans le nom de paquet.

Pour publier une version GitHub officielle, fusionner d'abord les changements validés dans `main`, puis créer et pousser un tag :

```powershell
git checkout main
git pull
git tag v0.14.0
git push origin v0.14.0
```

Le workflow de Release se charge alors de compiler l'APK et de l'attacher à la Release GitHub.

## Mise à jour automatique depuis l'application

La détection d'une nouvelle version et le téléchargement/installation guidés depuis l'application ne sont pas encore développés. Pour le moment, les APK sont récupérées depuis les artefacts GitHub Actions ou depuis une Release GitHub une fois celle-ci publiée.
