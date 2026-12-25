# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

La Release de transition v0.18.0 (versionCode 39) est publiée et installée sur le téléphone HONOR. Elle accepte les adresses de l'ancien et du nouveau dépôt pour préparer le changement de nom.

## Reste à faire — MeteoComparateur

### Dernier contrôle de la transition
- [x] Installer v0.18.0 par-dessus l'application existante et confirmer la version sur le téléphone HONOR.
- [ ] Lire et comparer le contenu de `SHA256SUMS.txt` avec le SHA-256 de l'APK. GitHub expose bien les deux fichiers et leurs empreintes d'assets, mais le contenu du fichier de sommes n'a pas encore pu être lu indépendamment.
- [ ] Après le renommage, vérifier que l'application trouve la Release depuis le nouveau dépôt et qu'une mise à jour est proposée correctement.

**Dernière Release publiée :**
- Titre : `MeteoComparateur v0.18.0`
- Tag : `v0.18.0`

### Renommage en MeteoVerif
- [x] Effectuer une recherche publique simple sur « MeteoVerif » et « Meteo Verif » : aucun projet portant exactement ce nom n'est clairement ressorti. Le projet distinct « Verif » (WFRT), outil en ligne de commande d'évaluation de prévisions, existe ; la mention de non-affiliation reste donc dans le README.
- [ ] Renommer le dépôt GitHub `shenri52/MeteoComparateur` en `shenri52/MeteoVerif`. **Action ponctuelle à faire par le propriétaire dans GitHub :** Settings → General → Repository name → Rename. L'intégration GitHub disponible ici permet de gérer le code et les Pull Requests, mais n'expose pas l'opération administrative de renommage.
- [ ] Une fois le dépôt renommé, actualiser les références restantes : nom affiché de l'application, README et documentation, workflows, liens, noms d'artefacts et APK, titres des futures Releases.
- [ ] Préserver impérativement l'identifiant Android effectif `fr.meteocomparateur.debug`, le namespace/package Kotlin `fr.meteocomparateur`, la clé de signature, les tags et l'historique des Releases.
- [ ] Contrôler les URL de mise à jour, les workflows, les contrôles de sécurité et la compilation sous le nouveau nom.
- [ ] À la toute fin : inventorier les branches restantes, te présenter la liste et supprimer les branches inutiles.

## À étudier ultérieurement — ne pas traiter maintenant
- Réexaminer les fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, notamment ICON-D2 et éventuellement ECMWF AIFS.
- Étudier les marées uniquement si les données sont gratuites et peuvent être reliées à la ville sélectionnée.
- Étudier un historique météo : mois en cours, récapitulatif des trois derniers mois et recherche par date et ville.

## Les étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les modifications et effectuer une revue complète du code.
2. Exécuter les tests et contrôles de sécurité ; ne fusionner qu'après réussite.
3. Vérifier la version, le `versionCode` et le build signé sur `main`.
4. Vérifier que le workflow de publication est prêt.
5. Fournir systématiquement le **titre exact** et le **tag exact** de la Release.

**B — Utilisateur**
1. Créer et publier la Release GitHub avec le titre et le tag fournis.
2. Laisser GitHub Actions joindre automatiquement l'APK signé et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Assistant puis utilisateur**
1. Vérifier la Release, les deux fichiers et la somme SHA-256.
2. Confirmer que la version est prête pour le test sur le téléphone HONOR.
3. Après le retour du test, corriger si nécessaire et actualiser cette feuille de route.
