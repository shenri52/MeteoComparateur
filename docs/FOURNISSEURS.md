# Fournisseurs météo — état actuel

Dernière vérification des conditions : 26/12/2026. Ce document décrit les six familles de modèles et la variante AROME à 15 minutes affichées par l'application. Les conditions des services peuvent évoluer.

## Météo-France — AROME HD via Open-Meteo

- L'application interroge l'API Open-Meteo avec le modèle AROME France HD ; aucun compte ni jeton Météo-France n'est requis.
- Les données de prévision fournies par l'API Open-Meteo sont sous **CC BY 4.0**. L'application doit créditer Open-Meteo, fournir un lien vers la licence et signaler les éventuelles modifications.
- Le modèle source est produit par Météo-France ; conserver cette attribution.
- 
- Références : https://open-meteo.com/en/license et https://open-meteo.com/en/docs/meteofrance-api.

## AROME France 15 min — Météo-France via Open-Meteo

- Variante temporelle du modèle AROME France, distincte de l'AROME France HD horaire déjà affiché, mais appartenant à la même famille de modèle.
- Prévisions à pas de 15 minutes sur six heures, actualisées toutes les heures ; résolution spatiale standard d'environ 2,5 km.
- Variables utilisées : température à 2 m, vent moyen à 10 m et précipitations. Les cumuls de précipitations sont fournis pour chaque pas de 15 minutes.
- Pas de probabilité de précipitation ni de rafales à 10 m dans cette variante. Les données sont regroupées en fenêtres horaires complètes se terminant à l'heure pile ; chaque fenêtre exige quatre pas consécutifs de 15 minutes. Les fenêtres incomplètes ou décalées sont écartées pour éviter de présenter un cumul sous une heure incorrecte.
- API Open-Meteo gratuite pour usage non commercial, sans compte ni clé dans l'application ; attribution Météo-France et Open-Meteo, licence CC BY 4.0.
- Cache local distinct, avec la même durée de 20 minutes que les autres requêtes Open-Meteo.
- Références : https://open-meteo.com/en/docs/meteofrance-api et https://open-meteo.com/en/license.

## ARPEGE Europe — Météo-France via Open-Meteo

- L'application interroge le modèle distinct `meteofrance_arpege_europe` ; il ne s'agit pas de l'AROME HD déjà présent.
- Résolution d'environ 11 km, échéances horaires, prévisions jusqu'à quatre jours et actualisation toutes les six heures selon la documentation Open-Meteo.
- Ce modèle à maille plus large complète AROME HD (environ 1,5 km) en apportant une comparaison à échelle européenne. L'application utilise les prochaines 24 heures.
- Données de l'API Open-Meteo sous **CC BY 4.0** : créditer Open-Meteo et Météo-France, lier la licence et signaler les modifications.
- Référence : https://open-meteo.com/en/docs/meteofrance-api et https://open-meteo.com/en/license.

## ICON — DWD via Open-Meteo

- L'application interroge Open-Meteo pour le modèle ICON du service météorologique allemand DWD.
- Les données de l'API Open-Meteo sont sous **CC BY 4.0** : créditer Open-Meteo et le producteur du modèle, lier la licence et signaler les modifications.
- Référence : https://open-meteo.com/en/license et https://open-meteo.com/en/docs.

## Infoclimat — GFS

- Prévisions GFS via l'API JSON publique de prévisions automatiques d'Infoclimat.
- Conditions annoncées par Infoclimat : usage raisonnable et non commercial ; moins de 5 000 requêtes sur 24 heures et moins d'une requête par seconde pour l'ensemble des API de prévisions.
- L'application doit mentionner Infoclimat et fournir un lien vers son site/API.
- Le connecteur limite la fréquence à une requête par seconde et conserve les réponses en cache pendant une heure ; les coordonnées sont adaptées à la ville sélectionnée.
- La pluie est fournie en cumuls de trois heures : ne pas la comparer à un cumul horaire sans fenêtres strictement identiques.
- Référence : https://www.infoclimat.fr/api-previsions-meteo.html.

## MET Norway — Locationforecast

- API Locationforecast publique, sans clé API ; données réutilisables sous **CC BY 4.0** et **NLOD 2.0** sauf mention contraire.
- Attribution demandée : « Données de MET Norway », avec lien vers la source et la licence.
- Chaque requête doit contenir un User-Agent identifiant l'application et un moyen de contact. Le User-Agent actuel renvoie vers le dépôt GitHub public où les issues sont ouvertes.
- Les réponses doivent être mises en cache. Le client respecte les en-têtes HTTP Expires et Cache-Control: max-age, avec un délai minimal local de trois heures ; ne pas répéter une requête identique avant son expiration.
- Pour Locationforecast hors pays nordiques, la documentation recommande d'attendre au moins la moitié de l'intervalle de mise à jour, soit trois heures entre deux demandes identiques.
- Les coordonnées sont arrondies à quatre décimales. L'application ne sollicite pas le service lorsque l'utilisateur ne l'utilise pas.
- Confidentialité et architecture : l'application conserve l'accès direct à MET Norway. Sa FAQ confirme que cet accès est acceptable pour un trafic modéré ; l'application personnelle fonctionne à faible volume et sans requêtes en arrière-plan.
- Références : https://api.met.no/doc/TermsOfService, https://api.met.no/doc/License et https://api.met.no/doc/locationforecast/FAQ.

## UKMO Global — Met Office via Open-Meteo

- L'application interroge Open-Meteo pour le modèle UKMO Global du Met Office britannique.
- Données sous **CC BY-SA 4.0**. Les données UKMO et les produits qui en sont dérivés doivent être redistribués sous cette licence ou une licence compatible (partage à l'identique). Cette exigence est distincte de la licence CC BY 4.0 utilisée pour les autres modèles Open-Meteo.
- L'offre gratuite Open-Meteo est réservée à l'usage non commercial : moins de 10 000 appels/jour, 5 000/heure et 600/minute. L'application personnelle, gratuite et sans publicité correspond à l'usage non commercial décrit par Open-Meteo.
- Les données UKMO ont un retard de publication d'environ quatre heures ; le modèle Global est actualisé toutes les six heures.
- Attribution : UK Met Office et Open-Meteo ; ne pas laisser penser que le Met Office approuve l'application et ne pas utiliser ses logos.
- Références : https://open-meteo.com/en/docs/ukmo-api et https://creativecommons.org/licenses/by-sa/4.0/.

## Bilan de conformité pour l'application actuelle

L'application est distribuée gratuitement, sans publicité ni abonnement, pour un usage personnel. Les six sources sont donc compatibles avec ce cadre, sous réserve de respecter les obligations ci-dessus.

Points de vigilance :
1. conserver les crédits et liens de licence dans À propos ;
2. ne pas transformer l'application en service commercial ou financé par la publicité sans revoir les droits Open-Meteo et Infoclimat ;
3. traiter les données et résultats dérivés d'UKMO sous CC BY-SA 4.0 ou licence compatible ;
4. revérifier ces conditions avant toute diffusion à un public plus large ou changement de modèle.

Aucun jeton fournisseur personnel n'est nécessaire dans la version actuelle. La clé Android de signature conservée dans GitHub Actions est un secret technique distinct et ne doit jamais être publiée.
