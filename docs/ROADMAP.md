# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### 1. Modèles météo
- [ ] Évaluer ARPEGE Europe dans l'application : vérifier la disponibilité effective des données et son apport par rapport à AROME dans « En bref », « Meilleurs créneaux » et la matrice.

ECMWF AIFS reste écarté pour l'instant : ses échéances natives de 6 heures ne conviennent pas à la comparaison horaire sur 24 heures.

### 2. Validation finale sur le HONOR
- [ ] Après la fin des développements et la Release finale, vérifier la localisation « Ma position », l'accueil, la matrice (lisibilité et défilement sur 24 h), les points de pluie Infoclimat (un cumul GFS de 3 h réparti sur les trois heures concernées), les détails horaires, les meilleurs créneaux et le parcours de mise à jour.

## Décisions et vérifications terminées

- [x] ARPEGE Europe intégré comme sixième modèle ; son intérêt réel dans l'application reste à évaluer.
- [x] Étude d'ICON-D2 terminée : sa zone est centrée sur l'Europe centrale. Sa couverture ne convient pas à une comparaison homogène pour les communes françaises ; le modèle n'est donc pas retenu pour l'application.
- [x] ECMWF AIFS examiné : non retenu pour le moment en raison de ses échéances natives espacées de 6 heures.
- [x] Matrice horaire intégrée : couleur pour la température et point bleu pour la pluie ; le cas particulier du cumul Infoclimat sur 3 h est expliqué.
- [x] Corrections de navigation, des cartes horaires et de la localisation « Ma position » intégrées ; le fonctionnement réel de la localisation reste à confirmer sur le HONOR.
- [x] Décalage horaire Infoclimat corrigé : les horodatages JSON sans fuseau sont interprétés en UTC et l'ancien cache est écarté.
- [x] Cache météo, validation des données, User-Agent MET Norway et vérification des mises à jour renforcés.
- [x] Build Android signé et artefact APK disponibles sur main après l'intégration d'ARPEGE.
- [x] Scan complet de l'historique Git avec Gitleaks réussi ; aucune alerte GitHub Secret Scanning, confirmé par l'utilisateur.
- [x] Relecture complète du code par l'assistant ; aucun autre avis IA sollicité.

## Étapes de publication — à chaque nouvelle Release

**A — Assistant**
1. Terminer les développements et corrections.
2. Exécuter les tests et effectuer la relecture complète du code.
3. Vérifier le scan de sécurité.
4. Confirmer le build signé sur main et la disponibilité de l'APK.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre préparés.
2. Laisser GitHub Actions joindre automatiquement l'APK et `SHA256SUMS.txt` ; ne pas téléverser l'APK manuellement.

**C — Utilisateur — validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, la localisation, la matrice, les détails horaires, les meilleurs créneaux et le mécanisme de mise à jour.
