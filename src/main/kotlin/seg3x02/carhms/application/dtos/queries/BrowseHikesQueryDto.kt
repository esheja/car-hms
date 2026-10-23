package seg3x02.carhms.application.dtos.queries

import java.time.LocalDate

/** Parcourir les randonnées. Tous les critères sont optionnels (H32 : inclut les randonnées complètes). */
data class BrowseHikesQueryDto(
    val trailName: String? = null,
    val date: LocalDate? = null,
    /** facile, modéré, difficile, très difficile */
    val difficulty: String? = null,
    /** Filtre « Pour moi » (H3) : exige un randonneur connecté. */
    val forMeOnly: Boolean = false,
    /** Courriel du randonneur connecté, null pour un visiteur. */
    val requesterEmail: String? = null
)
