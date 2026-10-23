package seg3x02.carhms.application.dtos.queries

/** Déclenchée par le planificateur la veille de la randonnée (H5, H21, H31). */
data class SendHikeReminderDto(
    val hikeId: String
)
