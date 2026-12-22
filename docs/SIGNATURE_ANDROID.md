# Signature Android — migration vers une clé de publication dédiée

## Ancienne signature

La version publiée 0.14.6 et les APK installés avant la migration utilisent l'ancien keystore Android debug persistant du workflow CI, alias `androiddebugkey`.

Empreinte SHA-256 de l'ancien certificat :

```
6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38
```

Cette signature ne doit plus être utilisée pour les prochaines publications après la transition.

## Nouvelle clé de publication

Une clé RSA 4096 bits a été générée localement sur le PC Windows de confiance avec le script `scripts/generate-release-keystore.ps1`.

- Fichier : `MeteoComparateur-release.jks`
- Alias : `meteocomparateur-release`
- Type : JKS
- Empreinte SHA-256 du certificat :

```
9c7db8b25984308c3b50898a3ac51d3aa4cacff375f9801b26890a52172c1757
```

Le fichier JKS doit être conservé sur deux supports hors ligne distincts. Le mot de passe doit rester dans un gestionnaire sécurisé. Le JKS et son export Base64 ne doivent jamais être commités, envoyés en pièce jointe ou ajoutés aux artefacts GitHub.

Les quatre secrets de dépôt suivants ont été configurés manuellement par le propriétaire :
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Aucune valeur secrète n'est inscrite dans le dépôt, les workflows ou les journaux. La PR #21 est fusionnée. Le build PR a validé la compilation avec une clé temporaire ; un lancement manuel sur `main` reste nécessaire pour tester les secrets de publication.

## Comportement CI activé dans main

- Les compilations de Pull Request et les compilations de branches autres que `main` utilisent une clé temporaire jetable. Elles ne peuvent pas lire les secrets de publication.
- Les compilations de confiance sur `main`, la vérification périodique et les publications de tags utilisent le keystore fourni par les secrets GitHub.
- Les workflows décodent le keystore dans le répertoire temporaire du runner, limitent ses permissions et vérifient son empreinte avant de compiler.
- Le workflow de publication refuse les tags dont le commit n'appartient pas à l'historique protégé de `main`.
- Gradle reçoit le chemin et les mots de passe via l'environnement du runner ; aucun secret n'est codé en dur dans le fichier Gradle.
- L'empreinte attendue est également épinglée dans l'application pour vérifier les APK téléchargés.

## Transition obligatoire sur le téléphone

Android n'autorise pas la mise à jour d'une application installée avec un APK signé par un certificat différent. Le passage de l'ancien certificat au nouveau imposera donc une désinstallation unique.

Avant cette désinstallation :
1. Télécharger l'APK de transition dans le dossier public **Téléchargements** du téléphone.
2. Vérifier que le fichier `MeteoComparateur.apk` est bien présent dans ce dossier partagé. Il ne doit pas être uniquement dans le stockage privé de l'application.
3. Noter que la désinstallation effacera les préférences locales, notamment la ville sélectionnée et les caches météo.
4. Désinstaller l'ancienne application, puis installer l'APK de transition depuis Téléchargements.
5. Vérifier le lancement, la sélection de ville, les quatre fournisseurs et la vérification des mises à jour.

Le mécanisme de mise à jour intégré télécharge désormais dans le dossier public Téléchargements. La vérification SHA-256 et du certificat s'effectue sur une copie temporaire privée ; l'APK original reste dans le dossier partagé jusqu'à son installation ou sa suppression explicite.

Ne jamais publier la version de transition avant que l'APK signé avec la nouvelle clé ait été compilé, vérifié et que l'utilisateur ait confirmé être prêt à effectuer la réinstallation. Après la transition, toutes les versions futures devront conserver exactement cette nouvelle clé.

## Vérification manuelle

Pour afficher le certificat localement :

```powershell
keytool -list -v -keystore "$env:USERPROFILE\Documents\MeteoComparateur-Signing\MeteoComparateur-release.jks" -alias meteocomparateur-release
```

Ne jamais transmettre le keystore, son export Base64 ni les mots de passe.
