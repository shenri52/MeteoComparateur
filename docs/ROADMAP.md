# Feuille de route — MeteoComparateur

Mise à jour : 25 décembre 2026.

## Reste à faire

### Corrections après installation de la v0.17.1
- [ ] Finaliser les ajustements de l'écran Résumé : cumul de pluie sur 6 h, écart entre modèles et indication en gras du nombre de modèles signalant de la pluie.
- [ ] Finaliser la matrice « Évolution du temps sur 24 heures » : gouttes décalées avec quantité en mm, centrées sans quantité, et légende aérée.
- [ ] Finaliser la mise en page de À propos : confidentialité et fournisseurs.
- [ ] Relire le code, compléter les tests et vérifier la sécurité.
- [ ] Préparer et publier la prochaine version (v0.17.2, sous réserve de validation du numéro de version).

### Validation finale sur le HONOR
- [ ] Installer la prochaine Release et vérifier le résumé, la matrice, les détails horaires, les meilleurs créneaux, la localisation et le mécanisme de mise à jour.

## À étudier ultérieurement — ne pas traiter pour le moment
- [ ] Étudier ultérieurement ICON-D2 et éventuellement ECMWF AIFS, sans élargir le résumé tant que leur intérêt n'est pas confirmé.
- [ ] Réexaminer les trois fournisseurs précédemment retirés pour un éventuel ajout au détail horaire uniquement, sans les intégrer au résumé.
- [ ] Étudier l'ajout des horaires de marées, uniquement si les données sont librement accessibles et peuvent être reliées à la ville sélectionnée.
- [ ] Étudier un historique météo : données journalières pour le mois en cours, récapitulatif mensuel des trois derniers mois pour la ville sélectionnée et recherche par date et ville.
- [ ] Trouver un nom distinctif pour l'application, puis renommer l'application Android et le dépôt GitHub ensemble.

## Terminé
- [x] Release v0.17.1 publiée avec l'APK et le fichier SHA256SUMS.
- [x] Version Android v0.17.1 : `versionName 0.17.1`, `versionCode 34`.
- [x] Tests et compilation Android réussis sur `main` ; APK signé généré.
- [x] Scan complet de l'historique Git avec Gitleaks réussi.
- [x] ARPEGE Europe intégré comme sixième modèle.
- [x] Matrice horaire sur 24 h intégrée, avec explication du cumul Infoclimat sur 3 h.
- [x] Vérification des sources, cache météo, validation des données et mécanisme de mise à jour renforcés.
- [x] Nettoyage des branches terminé : seule la branche `main` est conservée après fusion des travaux précédents.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les développements et corrections.
2. Exécuter les tests et effectuer la relecture complète du code.
3. Vérifier le scan de sécurité.
4. Confirmer le build signé sur `main`, la correspondance entre `versionName` et le tag, et l'augmentation de `versionCode`.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.
3. Vérifier la présence des deux fichiers.

**C — Validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
