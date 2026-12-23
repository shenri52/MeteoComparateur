# Feuille de route — Météo Comparateur

Mise à jour : 23 décembre 2026. Version préparée : 0.16.5 (build signé de confiance réussi ; Release non publiée).

## Reste à faire

### Application
- [ ] Étudier ultérieurement la recommandation automatique du meilleur modèle (mise en attente, hors des améliorations actuelles de l'interface).

### Fiabilité météo
- [ ] Après fusion, vérifier que la collecte publie bien le nouveau résumé de fiabilité et conserve les agrégats historiques.
- [ ] Laisser s'accumuler les observations : premier recul exploitable après 96 h ; au moins 24 observations pour température/vent et 12 cas de pluie par horizon pour le CSI.
- [ ] Contrôler sur plusieurs collectes que la rétention de 7 jours purge bien les prévisions brutes et que les alertes de taille d'archive fonctionnent.

### Sécurité finale
- [ ] En toute dernière étape, lancer un scan complet de l'historique Git avec Gitleaks ou TruffleHog.
- [ ] Vérifier si GitHub Secret Scanning est activé et traiter tout résultat éventuel.
- [x] Bilan général avec une autre IA (interface, sécurité et fonctionnement) : terminé.

La revue périodique des dépendances et des permissions reste automatisée chaque semaine. Aucun test de nouvelle APK sur le HONOR avant la fin de tous les points ci-dessus.

## Étapes de publication — à effectuer seulement quand le reste est terminé

**A — Assistant**
1. Terminer les développements et contrôles.
2. Vérifier la collecte, la rétention et les scores de fiabilité.
3. Effectuer l'audit final de sécurité.
4. Confirmer le build signé de confiance sur `main`.

**B — Toi**
1. Ouvrir https://github.com/shenri52/MeteoComparateur/releases.
2. Créer la Release `v0.16.5` sur `main), titre `MeteoComparateur v0.16.5`.
3. Publier sans téléverser manuellement l'APK : GitHub Actions ajoute `MeteoComparateur.apk` et `SHA256SUMS.txt`.

**C — Toi, une seule fois à la fin**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'interface, la nouvelle marge du graphique et le mécanisme de mise à jour.
3. Confirmer le nettoyage des fichiers temporaires après installation.

Ne pas publier ni installer avant validation complète de l'étape A.
