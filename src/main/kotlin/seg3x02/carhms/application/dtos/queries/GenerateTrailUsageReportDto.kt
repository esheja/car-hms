package seg3x02.carhms.application.dtos.queries

import java.time.LocalDate

/** Générer le rapport d'utilisation d'un sentier pour une période (administrateur seulement). */
data class GenerateTrailUsageReportDto(
    val adminEmail: String,
    val trailId: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)