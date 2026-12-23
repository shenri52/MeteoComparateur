# Politique de sécurité

## Signaler une vulnérabilité

Ne publiez pas de mot de passe, de jeton, de fichier de signature, de données personnelles ou de détails exploitables d'une vulnérabilité dans une issue publique.

Pour signaler un problème de sécurité, utilisez **Security → Report a vulnerability** dans le dépôt GitHub afin d'ouvrir un avis privé, si cette fonction est proposée. Si elle n'est pas disponible, contactez le mainteneur par un canal privé avant toute divulgation publique.

Merci d'indiquer :
- la version ou le commit concerné ;
- le composant affecté (application Android, workflow, collecteur ou documentation) ;
- les étapes de reproduction et l'impact observé ;
- une preuve de concept minimale, sans données réelles ni secrets.

## Périmètre

Les éléments concernés sont l'application Android, les workflows GitHub Actions, les scripts de collecte et les fichiers de configuration du dépôt.

L'application est distribuée directement par APK. Les mises à jour doivent conserver l'identifiant de paquet et le certificat de signature attendu.
