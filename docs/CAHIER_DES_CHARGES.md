# Cahier des charges — Météo Comparateur

## 1. Objectif

Application Android native, gratuite et légère, destinée à comparer les prévisions de plusieurs modèles météorologiques pour une ville choisie par l'utilisateur. Distribution directe par APK, sans publication Google Play.

## 2. Fonctions de l'application

- Une ville active à la fois, sélectionnée par recherche ou localisation ponctuelle.
- Prévisions sur 24 heures issues de Météo-France AROME HD via Open-Meteo, ICON EU via Open-Meteo, Infoclimat GFS et MET Norway.
- Résumé comparatif, graphique des températures et détail horaire par fournisseur.
- Comparaison des cumuls de pluie en respectant les fenêtres temporelles réelles de chaque source.
- Écran Fiabilité affichant les scores statistiques calculés par la collecte centralisée.
- Mise à jour de l'application depuis les Releases GitHub, avec validation finale par l'installateur Android.

## 3. Fiabilité centralisée

- Collecte automatique toutes les six heures, indépendante de l'ouverture de l'application.
- Une commune de référence proche du centre géographique par département métropolitain, avec conservation des points prioritaires configurés.
- Deux stations Météo-France candidates les plus proches, dans un rayon de 80 km, évaluées séparément.
- Comparaison des prévisions et observations après 96 heures de recul.
- Scores MAE, biais et RMSE pour température, vent et précipitations lorsque les fenêtres horaires sont complètes.
- Rétention de 14 jours pour les prévisions brutes et conservation des agrégats mensuels.
- Les données CSV départementales sont temporaires sur GitHub Actions et ne sont pas intégrées au dépôt.

## 4. Batterie et réseau

- Pas de suivi GPS permanent ni de localisation en arrière-plan.
- Les prévisions de l'écran principal sont actualisées à l'ouverture, à la reprise et sur action manuelle.
- La collecte de fiabilité est exécutée par GitHub Actions, pas par le téléphone.
- Respect des limites de requêtes et des règles de cache des fournisseurs.

## 5. Données et sécurité

- Aucun secret réel ni jeton personnel dans le dépôt ou l'APK.
- Stockage local limité aux préférences, à la ville sélectionnée et à un historique météo borné.
- Permissions Android limitées aux besoins : Internet, localisation ponctuelle et installation guidée des APK.
- `allowBackup=false` dans le manifeste.
- Vérification du certificat de signature à chaque build ; interdiction de générer une nouvelle clé automatiquement.
- Audit de sécurité, dépendances et workflows avant stabilisation définitive.

## 6. Qualité des comparaisons

- Distinguer fournisseur, API et modèle météorologique.
- Harmoniser unités, fuseaux horaires et échéances sans masquer les périodes de cumul.
- Afficher une donnée manquante comme indisponible, jamais comme une valeur inventée.
- Ne comparer les précipitations que lorsque les fenêtres de cumul sont exactement compatibles.
- Ne présenter aucun score comme fiable avant d'avoir atteint un échantillon suffisant et un recul temporel représentatif.

## 7. Critères de validation

- Recherche, sélection et changement de ville fonctionnels.
- Résumé, graphique, détail horaire, fiabilité et À propos accessibles sans blocage.
- Données cohérentes sur plusieurs jours : heures, unités, valeurs nulles et trous de séries.
- Installation et mise à jour APK sans désinstallation lorsque la signature est identique.
- Collecte automatique couvrant environ 96 points métropolitains, un par département, et réutilisant les CSV téléchargés.
- Audit de sécurité et validation générale avant de considérer la version comme définitive.
