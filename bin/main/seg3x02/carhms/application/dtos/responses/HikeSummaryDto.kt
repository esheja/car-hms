package seg3x02.carhms.application.dtos.responses

import java.time.LocalDateTime

/** Résumé d'une randonnée affiché par « Parcourir les randonnées ». Aucune coordonnée de l'organisateur (H30). */
data class HikeSummaryDto(
    val hikeId: String,
    val title: String,
    val trailName: String,
    val startDateTime: LocalDateTime,
    val difficulty: String,
    val organizerName: String,
    val remainingPlaces: Int,
    /** Vrai si la randonnée est complète : mention « liste d'attente » (H32). */
    val waitlistOnly: Boolean,
    val status: String
)
