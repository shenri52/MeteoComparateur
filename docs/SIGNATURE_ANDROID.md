# Signature Android — état réel et migration prévue

## Signature actuellement utilisée

La version publiée 0.14.6 et les versions précédentes de cette chaîne utilisent le fichier `~/.android/debug.keystore`, alias `androiddebugkey`, mot de passe `android`. Gradle applique cette signature aux variantes Debug et Release. Le workflow GitHub Actions restaure le fichier depuis le cache `meteocomparateur-debug-signing-key-v1`.

Empreinte SHA-256 actuelle du certificat :

```
6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38
```

**Important :** cette clé est persistante et contrôlée par le workflow, mais elle n'est pas une clé de publication dédiée protégée par les Secrets GitHub. Le mot de passe est connu et la clé est conservée dans un cache Actions. Il ne faut donc pas présenter cette configuration comme une clé privée de release correctement protégée.

L'application 0.14.7 vérifie l'empreinte du certificat de l'APK téléchargé avant de transmettre le fichier à l'installateur Android. L'empreinte épinglée doit être mise à jour au moment de la migration.

## Migration vers une vraie clé de publication

La migration est volontairement en attente de la création de la clé et de la configuration des Secrets GitHub. Ne pas modifier le certificat de signature dans Gradle avant d'avoir réalisé les étapes suivantes.

1. Générer localement un keystore JKS dédié à MeteoComparateur, avec un mot de passe robuste.
2. Conserver une copie chiffrée hors ligne du fichier JKS et des mots de passe, dans un emplacement sauvegardé.
3. Configurer les secrets de dépôt GitHub Actions :
   - `ANDROID_KEYSTORE_BASE64` : contenu Base64 du keystore ;
   - `ANDROID_KEYSTORE_PASSWORD` : mot de passe du keystore ;
   - `ANDROID_KEY_ALIAS` : alias choisi ;
   - `ANDROID_KEY_PASSWORD` : mot de passe de la clé.
4. Modifier Gradle et les workflows pour décoder le keystore uniquement dans le runner de confiance. Les Pull Requests ne doivent jamais avoir accès à ces secrets.
5. Vérifier la signature et son empreinte sur un APK de test avant toute publication.
6. Mettre à jour l'empreinte épinglée dans l'application et publier la version de transition.

Android n'autorise pas le remplacement d'une application installée par un APK portant un certificat différent. Le passage à cette nouvelle clé nécessitera donc une désinstallation puis une installation propre de la version de transition. Les versions suivantes devront conserver la nouvelle clé sans exception.

## Protection de GitHub

La double authentification du compte est déjà activée par le propriétaire du dépôt. Il reste à configurer des règles de protection pour `main` et les tags `v*` : fusion par Pull Request, contrôles CI requis, interdiction de force-push et protection contre la suppression ou le déplacement des tags de publication.

La collecte des données météo doit écrire uniquement dans la branche `reliability-data`, jamais dans `main`.
