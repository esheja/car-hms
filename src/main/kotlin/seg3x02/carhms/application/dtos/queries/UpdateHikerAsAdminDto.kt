package seg3x02.carhms.application.dtos.queries

/** Mise à jour par un administrateur : adhésion, niveau, certification et niveau d'organisateur. */
data class UpdateHikerAsAdminDto(
    val adminEmail: String,
    val hikerEmail: String,
    /** active, expirée, suspendue */
    val membershipStatus: String? = null,
    val skillLevel: String? = null,
    val certification: CertificationDto? = null,
    val organizerLevel: String? = null
)
