package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3x02.carhms.application.dtos.responses.TrailUsageReportDto

interface GenerateTrailUsageReport {
    /** Compte les randonnées tenues, les participants et les annulations d'un sentier pour une période. */
    fun generateReport(query: GenerateTrailUsageReportDto): TrailUsageReportDto
}