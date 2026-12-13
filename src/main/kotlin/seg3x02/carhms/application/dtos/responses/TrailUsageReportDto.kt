package seg3x02.carhms.application.dtos.responses

import java.time.LocalDate

/** Résultat du rapport d'utilisation d'un sentier. */
data class TrailUsageReportDto(
    val trailId: String,
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    /** Randonnées tenues (terminées) pendant la période. */
    val hikesHeld: Int,
    /** Participants confirmés de ces randonnées. */
    val participants: Int,
    val hikesCancelled: Int
)