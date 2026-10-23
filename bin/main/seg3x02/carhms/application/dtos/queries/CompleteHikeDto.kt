package seg3x02.carhms.application.dtos.queries

/** Déclenchée par le planificateur lorsque la date de la randonnée est passée (H4, H5). */
data class CompleteHikeDto(
    val hikeId: String
)
