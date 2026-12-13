package seg3x02.carhms.application.dtos.responses

import java.time.LocalDate
import java.time.LocalDateTime

/** Un sentier qu'on peut choisir pour créer une randonnée. */
data class TrailDto(
    val trailId: String,
    val name: String,
    val difficulty: String,
    val season: String,
    val startLatitude: Double,
    val startLongitude: Double
)

/** Détails d'une randonnée ouverte ou complète. Aucune coordonnée de l'organisateur (H30). */
data class HikeDetailsDto(
    val hikeId: String,
    val title: String,
    val description: String,
    val trailId: String,
    val trailName: String,
    val startDateTime: LocalDateTime,
    val expectedDurationMinutes: Int,
    val registrationDeadline: LocalDateTime,
    val capacity: Int,
    val remainingPlaces: Int,
    val difficulty: String,
    val organizerName: String,
    val status: String
)

/** Une inscription active du randonneur connecté. */
data class MyRegistrationDto(
    val registrationId: String,
    val hikeId: String,
    val hikeTitle: String,
    val startDateTime: LocalDateTime,
    /** confirmée ou en liste d'attente */
    val status: String,
    /** Position en liste d'attente, null si confirmée. */
    val waitlistPosition: Int?,
    val hikeStatus: String
)

/** Profil du randonneur connecté. */
data class HikerProfileDto(
    val email: String,
    val fullName: String,
    val phone: String,
    val address: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val skillLevel: String,
    val membershipStatus: String,
    val organizer: Boolean,
    val organizerLevel: String?,
    val certificationExpiry: LocalDate?
)