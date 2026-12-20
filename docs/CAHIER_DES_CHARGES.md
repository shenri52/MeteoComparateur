# Cahier des charges — Version 1

## 1. But

Créer une application Android native, gratuite et légère qui rassemble les prévisions de plusieurs fournisseurs pour une ville unique sélectionnée par l'utilisateur.

L'application est un comparateur : elle affiche les prévisions publiées par les fournisseurs sans prétendre produire elle-même une prévision météorologique.

## 2. Périmètre fonctionnel

### Inclus en V1

- Une seule ville active à la fois.
- Recherche et sélection d'une ville.
- Affichage des prévisions de chaque fournisseur dans une vue dédiée.
- Vue de comparaison horaire, avec les fournisseurs en lignes et les heures en colonnes (ou une présentation adaptée aux petits écrans).
- Température, précipitations/probabilité de pluie, vent/rafales et autres champs communs lorsqu'ils sont disponibles.
- Indication de la source, du modèle lorsqu'il est connu, de l'heure de référence et de la dernière récupération.
- Actualisation à l'ouverture et par bouton manuel.
- Cache local pour réafficher les dernières données et limiter les requêtes.
- Paramètres propres à chaque fournisseur, dont saisie des identifiants gratuits si nécessaire.
- Gestion indépendante des erreurs et des quotas de chaque source.

### Explicitement hors V1

- Historique des prévisions et mesure de fiabilité.
- Notifications météo.
- Actualisation périodique en arrière-plan.
- Plusieurs villes simultanées.
- Compte utilisateur ou synchronisation distante.
- Serveur personnel et base de données distante.
- Version Web / GitHub Pages.

## 3. Batterie et réseau

- Aucun service météo permanent.
- Aucune tâche périodique de récupération.
- Aucune géolocalisation continue.
- Requêtes uniquement à l'ouverture ou après action explicite sur le bouton Actualiser.
- Le cache et une durée minimale entre requêtes évitent les appels répétés inutiles.
- Les règles de cache et de fréquence propres à chaque fournisseur prévalent.

## 4. Gratuité et conformité

- Aucun fournisseur ou service nécessitant un paiement.
- Les clés et jetons gratuits sont acceptables.
- Les comptes gratuits et procédures de souscription gratuites sont acceptables.
- Les quotas et conditions d'utilisation doivent être respectés.
- Les obligations d'attribution et licences des données doivent être visibles dans l'application et la documentation.
- Pas de scraping de pages Web lorsqu'une API officielle ou un flux autorisé est disponible.
- Toute source dont les conditions ne permettent pas clairement l'usage envisagé reste désactivée jusqu'à clarification.

## 5. Sécurité des identifiants

- Aucun secret réel dans Git.
- Les identifiants de développement locaux sont exclus par `.gitignore`.
- Les utilisateurs saisissent leurs propres identifiants dans les paramètres Android.
- Stockage local protégé, en s'appuyant sur Android Keystore.
- Aucun secret ne doit apparaître dans les journaux, rapports d'erreur ou captures de diagnostic.
- Ne jamais présenter une clé intégrée dans une APK comme un secret : elle peut être extraite.

## 6. Qualité des comparaisons

- Ne pas confondre fournisseur, API et modèle météorologique.
- Identifier le modèle utilisé quand le fournisseur le communique.
- Éviter de présenter deux fois le même modèle comme deux prévisions indépendantes.
- Harmoniser unités, fuseaux horaires et pas de temps sans masquer les différences d'origine.
- Afficher « non disponible » plutôt que fabriquer ou extrapoler une donnée absente.
- Ne pas calculer une moyenne globale dans cette première version.

## 7. Critères d'acceptation V1

- L'utilisateur peut choisir une ville et la remplacer.
- Chaque source fonctionne indépendamment.
- Les données d'une source sont identifiées et datées.
- La comparaison horaire aligne correctement les heures locales.
- Le bouton Actualiser déclenche une récupération explicite.
- L'ouverture n'entraîne pas de requête redondante lorsque le cache est encore valide.
- Aucune requête météo n'est lancée lorsque l'application est fermée.
- Aucun identifiant personnel n'est présent dans le dépôt Git.
