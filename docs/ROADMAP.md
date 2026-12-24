# Feuille de route — Météo Comparateur

Mise à jour : 24 décembre 2026.

## Reste à faire

### 1. Interface
- [ ] Corriger le contour et l'état visuel des boutons de navigation dès l'ouverture.
- [ ] Harmoniser le comportement et le contour des boutons de sélection des modèles dans « À propos ».
- [ ] Uniformiser la hauteur des cartes horaires.
- [ ] Simplifier les intitulés des modèles, afficher « Actualisé le… » à droite du titre et ajouter le modèle utilisé par MET Norway.
- [ ] Clarifier la présentation des fournisseurs et des licences dans « À propos ». 
- [ ] Réparer et vérifier le bouton « Ma position » sur Android/HONOR.

### 2. Présentation du graphique
- [ ] Étudier une représentation alternative en matrice horaire / mosaïque : une ligne par modèle, une colonne par heure, avec une couleur pour la température et un repère distinct pour la pluie.
- [ ] Comparer sa lisibilité avec le graphique actuel avant de décider d'un remplacement. Ne pas multiplier les courbes si cela surcharge la lecture.

### 3. Modèles météo
- [ ] Étudier ARPEGE et son apport par rapport à AROME.
- [ ] Étudier ICON-D2 2,2 km et vérifier la couverture des villes suivies.
- [ ] Étudier éventuellement ECMWF AIFS.
- [ ] N'intégrer un modèle que s'il apporte une information complémentaire exploitable. Vérifier alors son intérêt pour « En bref », « Meilleurs créneaux », « Pluie annoncée » et adapter le graphique si nécessaire.

### 4. Validation finale
- [ ] Après les corrections et la publication correspondante, effectuer le test final sur le HONOR : accueil, détail horaire, meilleurs créneaux et parcours complet de mise à jour.

## Vérifications déjà terminées

- [x] Convention Infoclimat confirmée : les clés JSON sans fuseau sont en UTC ; chaque cumul pluie de 3 h est horodaté à la fin de son intervalle.
- [x] Correction Infoclimat UTC fusionnée dans main (PR #65) ; ancien cache écarté et tests unitaires hiver/été ajoutés.
- [x] Tests Kotlin et compilation Android réussis sur la PR #65.
- [x] Build Android signé réussi sur main après la PR #65 ; artefact MeteoComparateur-APK disponible.
- [x] Scan complet de l'historique Git avec Gitleaks réussi sur main après la PR #65.
- [x] Relecture finale complète du code par l'assistant ; aucun autre avis IA sollicité.
- [x] User-Agent MET Norway utilisant la version réellement installée (PR #63).
- [x] GitHub Secret Scanning : aucune alerte, confirmé par l'utilisateur.
- [x] Secrets de signature limités à l'étape de build, APK debug séparé de l'APK release et tests Kotlin ajoutés à la CI (PR #56).
- [x] Cache Infoclimat robuste, valeurs non finies filtrées, résumé pluie sur 6 h corrigé, anciennes prévisions écartées après changement de ville et vérification de signature APK adaptée à Android récent (PR #57).
- [x] Copie et vérification des APK téléchargés déplacées hors du fil principal (PR #58).
- [x] Validation des valeurs Infoclimat dès leur réception (PR #62).

## Étapes de publication — à chaque nouvelle Release

**A — Assistant**
1. Terminer les corrections et les tests.
2. Effectuer la relecture complète du code.
3. Vérifier la sécurité.
4. Confirmer le build signé sur main et la disponibilité de l'APK.

**B — Utilisateur**
1. Créer la Release GitHub avec le tag et le titre correspondant à la version préparée.
2. Ne pas téléverser l'APK manuellement : GitHub Actions ajoute l'APK et SHA256SUMS.txt.

**C — Utilisateur — validation finale**
1. Installer la version publiée sur le HONOR.
2. Vérifier l'accueil, les meilleurs créneaux, le détail horaire et le mécanisme de mise à jour.
