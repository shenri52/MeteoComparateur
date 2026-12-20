# Automatisation Android (GitHub Actions)

Deux workflows sont prévus dans `.github/workflows/` :

- **`build-apk.yml`** : compile l'APK de débogage lors des changements de code Android sur `main` et les branches `feature/**`, ainsi que lors des Pull Requests vers `main`. L'APK est conservé comme artefact GitHub pendant 14 jours. Un lancement manuel est également possible depuis l'onglet Actions.
- **`release-apk.yml`** : se déclenche lorsqu'un tag commençant par `v` est poussé (par exemple `v1.0.0`). Il compile l'APK, calcule son empreinte SHA-256 et crée une Release GitHub avec les fichiers en pièces jointes.

## État initial et signature

Au démarrage du projet, le workflow de Release publie volontairement un APK **debug signé automatiquement par Android/Gradle**. Il est installable, mais ce n'est pas encore un APK de production optimisé.

Avant une première publication de production, nous configurerons la signature `release` avec un keystore privé et des secrets GitHub Actions (base64 du keystore, mot de passe du keystore, alias et mot de passe de la clé). Ces secrets ne seront jamais ajoutés au dépôt. Le workflow de Release pourra alors passer de `assembleDebug` à `assembleRelease` et joindre l'APK de production signé.

## Créer une version

Après validation du code et fusion dans `main`, créer puis pousser un tag versionné, par exemple :

```powershell
git checkout main
git pull
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions lancera alors la compilation et créera la Release. Ne pas pousser un tag tant que la version n'est pas prête à être publiée.

## Prérequis

Les workflows sont préparés, mais ils ne peuvent compiler qu'une fois le projet Android Gradle présent à la racine attendue, avec le wrapper `gradlew` et le module `app`. Le premier squelette Android permettra de valider réellement les deux workflows.
