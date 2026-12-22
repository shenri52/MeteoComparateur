# Signature Android et mises à jour

## Pourquoi les mises à jour échouaient

Les APK de test sont construits avec la variante `debug`. Le suffixe de cette variante est `.debug` et sa clé de signature ne doit pas servir de clé durable de publication.

Le contrôle des deux artefacts GitHub Actions de décembre 2026 a montré deux certificats différents :
- APK construit depuis `feature/android-foundation` : empreinte SHA-256 du certificat `cc1172270d1c08b9ea657bf25e164f83a36a3a08582d430cc3c99fa589544758` ;
- APK construit depuis `main` : empreinte SHA-256 du certificat `087857d7a333b39ec6c71ae7532713feeb54b321885a3b91f4e2896b395794e6`.

Android refuse une mise à jour si le nom de package est identique mais que le certificat est différent. Une compilation réussie ne suffit donc pas.

## Signature durable de la version publiée

Le workflow `.github/workflows/release-apk.yml` construit désormais la variante `release`, avec le même nom de package stable `fr.meteocomparateur` et une clé privée durable stockée dans les secrets GitHub Actions. La clé n'est jamais commise dans le dépôt.

### Créer la clé sur un PC Windows

Dans PowerShell, exécuter :

```powershell
keytool -genkeypair -v -keystore MeteoComparateur-release.jks -storetype JKS -keyalg RSA -keysize 2048 -validity 10000 -alias meteocomparateur -dname "CN=MeteoComparateur, O=shenri52, C=FR"
```

Choisir un mot de passe solide et le conserver dans un gestionnaire de mots de passe. Ne jamais perdre le fichier `MeteoComparateur-release.jks` ni ses mots de passe : toutes les futures mises à jour devront être signées avec cette même clé.

### Ajouter les secrets au dépôt

Dans GitHub : Settings → Secrets and variables → Actions → New repository secret.

Créer les quatre secrets suivants :
- `ANDROID_KEYSTORE_BASE64` : contenu Base64 du fichier JKS ;
- `ANDROID_KEYSTORE_PASSWORD` : mot de passe du keystore ;
- `ANDROID_KEY_ALIAS` : `meteocomparateur` ;
- `ANDROID_KEY_PASSWORD` : mot de passe de la clé.

Pour obtenir le contenu Base64 dans PowerShell :

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes(".\MeteoComparateur-release.jks"))
```

Ne pas coller le fichier JKS, les mots de passe ou la valeur Base64 dans un commit, une issue ou le code source.

Une fois ces secrets ajoutés, un tag `v*` déclenche la génération de l'APK publié. Le workflow vérifie sa signature avant de créer la release.

## Transition depuis les anciennes versions

Les APK de test précédents peuvent être signés avec une autre clé et/ou porter le suffixe de package `.debug`. Android ne permet pas de remplacer une application par une APK de même package signée avec un autre certificat. Une désinstallation unique peut donc être nécessaire pour passer à la première version publiée. Les mises à jour suivantes devront conserver la clé de publication créée ci-dessus.
