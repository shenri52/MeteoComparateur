# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### Préparer et valider la Release
- [ ] Corriger la version Android après l'échec de v0.17.0 : versionName 0.17.1 et versionCode 34.
- [ ] Exécuter les tests, la relecture complète et le scan de sécurité ; confirmer le build signé sur main.
- [ ] Publier v0.17.1 et vérifier que l'APK et SHA256SUMS.txt sont joints automatiquement.

### Validation finale sur le HONOR
- [ ] Après la Release, vérifier la localisation « Ma position », l'accueil, la matrice sur 24 h, les points de pluie Infoclimat (cumul GFS de 3 h), les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.

## Terminé

- [x] ARPEGE Europe intégré comme sixième modèle ; contrôle réel de l'API Open-Meteo réussi sur une position française : 48 échéances horaires et 48 valeurs disponibles pour la température, la pluie et le vent. Les températures diffèrent de celles d'AROME ; ARPEGE fournit donc un point de comparaison distinct.
- [x] Matrice horaire intégrée : couleur pour la température et point bleu pour la pluie ; le cas particulier du cumul Infoclimat sur 3 h est expliqué.
- [x] Corrections de navigation, des cartes horaires et de la localisation « Ma position » intégrées ; le fonctionnement réel de la localisation reste à confirmer sur le HONOR.
- [x] Décalage horaire Infoclimat corrigé : les horodatages JSON sans fuseau sont interprétés en UTC et l'ancien cache est écarté.
- [x] Cache météo, validation des données, User-Agent MET Norway et vérification des mises à jour renforcés.
- [x] Scan complet de l'historique Git avec Gitleaks réussi ; aucune alerte GitHub Secret Scanning, confirmé par l'utilisateur.
- [x] Relecture complète du code par l'assistant pour les changements déjà intégrés.

## Étapes à suivre à chaque nouvelle Release

**A — Assistant**
1. Terminer les développements et corrections.
2. Exécuter les tests et effectuer la relecture complète du code.
3. Vérifier le scan de sécurité.
4. Confirmer le build signé sur main et vérifier que versionName correspond au tag et que versionCode augmente.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Utilisateur — validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
