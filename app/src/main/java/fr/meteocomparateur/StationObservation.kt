package fr.meteocomparateur

import java.time.Instant

/**
 * Relevé météo utilisé par la vérification locale des prévisions.
 * Le client de collecte NOAA historique a été supprimé ; ce modèle reste partagé.
 */
data class StationObservation(
    val validAt: Instant,
    val temperatureC: Double?,
    val windKmh: Double?
)
