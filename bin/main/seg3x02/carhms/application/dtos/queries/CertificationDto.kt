package seg3x02.carhms.application.dtos.queries

import java.time.LocalDate

data class CertificationDto(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate
)
