# Automatisation Android (GitHub Actions)

Deux workflows sont prévus dans `.github/workflows/` :

- **`build-apk.yml`** : compile l'APK de débogage lors des changements de code Android sur `main` et les branches `feature/**`, ainsi que lors des Pull Requests vers `main`. L'APK est conservé comme artefact GitHub pendant 14 jours. Un lancement manuel est également possible depuis l'onglet Actions.
- **`release-apk.yml`** : se déclenche lorsqu'un tag commençant par `v` est poussé (par exemple `v1.0.0`). Il compile l'APK, calcule son empreinte SHA-256 et crée une Release GitHub avec les fichiers en pièces jointes.

## Compilation de développement

Le workflow installe Java 17 et Gradle 8.9 sur son environnement temporaire GitHub, puis lance `gradle assembleDebug`. Le wrapper Gradle n'est donc pas nécessaire dans le dépôt à ce stade.

L'APK de test est signé automatiquement avec le certificat Debug Android. Il est destiné aux essais, pas à une diffusion publique comme version finale.

## Signature de production

Avant une première publication de production, nous configurerons la signature `release` avec un keystore privé et des secrets GitHub Actions (keystore, mot de passe, alias et mot de passe de la clé). Ces secrets ne seront jamais ajoutés au dépôt. Le workflow de Release pourra alors passer de `assembleDebug` à `assembleRelease` et joindre l'APK de production signé.

La clé devra également être conservée dans une sauvegarde privée et sécurisée. Sa perte pourrait empêcher de publier des mises à jour compatibles avec les installations existantes.

## Créer une version publique

Après validation du code et fusion dans `main`, créer puis pousser un tag versionné, par exemple :

```powershell
git checkout main
git pull
git tag v1.0.0
git push origin v1.0.0
```

Ne pas pousser un tag tant que la version n'est pas prête à être publiée. Le workflow de Release reste séparé du workflow de compilation de test.

## État actuel

Le squelette Android est en place : module `app`, activité Kotlin minimale et configuration Gradle. La première exécution de GitHub Actions doit maintenant confirmer que le projet compile et que l'APK Debug est bien archivé.
