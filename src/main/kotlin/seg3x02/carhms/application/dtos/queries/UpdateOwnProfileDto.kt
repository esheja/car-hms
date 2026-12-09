package seg3x02.carhms.application.dtos.queries

/**
 * Mise à jour par le randonneur lui-même.
 * Ne contient volontairement PAS le niveau d'habileté (H24, annexe A.5).
 */
data class UpdateOwnProfileDto(
    val hikerEmail: String,
    val newEmail: String? = null,
    val newPassword: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val emergencyContact: EmergencyContactDto? = null,
    /** Randonneur connecté qui fait la demande. Par défaut, c'est le même randonneur (livrable 2). */
    val requesterEmail: String = hikerEmail
)
