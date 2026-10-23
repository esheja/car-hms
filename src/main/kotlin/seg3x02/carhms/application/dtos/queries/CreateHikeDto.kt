package seg3x02.carhms.application.dtos.queries

import java.time.LocalDateTime

data class CreateHikeDto(
    val organizerEmail: String,
    val title: String,
    val description: String,
    val trailId: String,
    val startDateTime: LocalDateTime,
    val expectedDurationMinutes: Int,
    val registrationDeadline: LocalDateTime,
    val capacity: Int
)
