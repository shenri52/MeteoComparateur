# Feuille de route — Météo Comparateur

Mise à jour : 23 décembre 2026. Version préparée : 0.16.5 (build signé de confiance réussi ; Release non publiée).

## Reste à faire

### Application
- [ ] Étudier ultérieurement la recommandation automatique du meilleur modèle (volontairement mise en attente).

### Fiabilité météo
- [x] Première collecte après migration : terminée avec succès ; résumé au schéma 2 publié.
- [x] Migration de l'archive brute vers gzip : terminée ; archive compressée d'environ 1,8 Mo, ancien fichier JSON absent.
- [x] Contrôle de taille : exécuté avec succès lors de cette collecte.
- [ ] Laisser mûrir les données : premier bilan général après 96 h et au moins 24 observations pour température/vent ; pluie : au moins 12 cas d'événement par horizon CSI.
- [ ] Vérifier sur plusieurs collectes que la rétention de 7 jours purge bien les prévisions brutes et que la taille reste sous les seuils d'alerte.
- [ ] Vérifier les premiers scores et la conservation des agrégats lorsqu'ils commenceront à être calculés (le fichier d'agrégats existe, mais il est encore vide : aucun score n'a atteint le délai de maturation).

### Sécurité finale
- [ ] En toute dernière étape, lancer un scan complet de l'historique Git avec Gitleaks ou TruffleHog.
- [ ] Vérifier si GitHub Secret Scanning est activé et traiter tout résultat éventuel.
- [x] Bilan général avec une autre IA (interface, sécurité et fonctionnement) : terminé.

La revue périodique des dépendances et des permissions reste automatisée chaque semaine. Aucun test de nouvelle APK sur le HONOR avant la fin de tous les points ci-dessus.

## Étapes de publication — à effectuer seulement quand le reste est terminé

**A — Assistant**
1. Terminer les développements et contrôles.
2. Vérifier la maturation des données, les scores, la rétention et les archives.
3. Effectuer l'audit final de sécurité.
4. Confirmer le build signé de confiance sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.5` sur `main`, titre `MeteoComparateur v0.16.5`.
3. Publier sans téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'interface et le mécanisme de mise à jour.
3. Confirmer le nettoyage des fichiers temporaires après installation.

Ne pas publier ni installer avant validation complète de l'étape A.
