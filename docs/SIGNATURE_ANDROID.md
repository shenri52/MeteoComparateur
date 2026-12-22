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

1. Utiliser le script `scripts/generate-release-keystore.ps1` sur le PC Windows de confiance. Il génère un JKS RSA 4096, son export Base64 et l'empreinte SHA-256 dans `Documents\\MeteoComparateur-Signing`. Le script n'écrit aucun mot de passe et refuse d'écraser un keystore existant.
2. Faire deux sauvegardes hors ligne du fichier JKS ; conserver le mot de passe dans un gestionnaire sécurisé. Le JKS et son export Base64 ne doivent jamais être commités ni envoyés en pièce jointe.
3. Ajouter les secrets du dépôt GitHub Actions :
   - `ANDROID_KEYSTORE_BASE64` : contenu Base64 du keystore ;
   - `ANDROID_KEYSTORE_PASSWORD` : mot de passe du keystore ;
   - `ANDROID_KEY_ALIAS` : alias choisi ;
   - `ANDROID_KEY_PASSWORD` : mot de passe de la clé.
4. Après confirmation des sauvegardes et des quatre Secrets, modifier Gradle et les workflows pour décoder le keystore uniquement dans les runners de confiance. Les Pull Requests ne doivent jamais avoir accès à ces secrets.
5. Construire un APK de validation sans le publier, vérifier son certificat, son paquet et son empreinte, puis vérifier que le workflow échoue proprement si un secret manque.
6. Préparer explicitement la transition sur téléphone : téléchargement de l'APK de migration dans le dossier Téléchargements public, désinstallation de l'ancienne application, puis installation de l'APK signé avec la nouvelle clé. Mettre à jour l'empreinte épinglée avant de publier.

Android n'autorise pas le remplacement d'une application installée par un APK portant un certificat différent. La migration imposera donc une désinstallation unique. L'APK de transition devra être téléchargé dans le dossier Téléchargements partagé avant la désinstallation, car les fichiers privés de l'application sont supprimés avec elle. Les versions suivantes devront conserver la nouvelle clé sans exception.

Le script de génération ne fait pas partie du processus de publication et ne crée aucun secret GitHub automatiquement. La configuration des quatre Secrets se fera ensuite dans Settings → Secrets and variables → Actions → New repository secret. Ne jamais coller les mots de passe dans une issue, une PR ou une conversation.

## Protection de GitHub

La double authentification du compte est déjà activée par le propriétaire du dépôt. Il reste à configurer des règles de protection pour `main` et les tags `v*` : fusion par Pull Request, contrôles CI requis, interdiction de force-push et protection contre la suppression ou le déplacement des tags de publication.

La collecte des données météo doit écrire uniquement dans la branche `reliability-data`, jamais dans `main`.
