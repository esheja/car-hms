package seg3x02.carhms.application.dtos.queries

data class CancelHikeDto(
    val hikeId: String,
    /** Organisateur de la randonnée ou administrateur (H10). */
    val actorEmail: String,
    val reason: String
)
