package seg3x02.carhms.domain.membre.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand un randonneur crée son compte.
data class RandonneurEnregistre(
    val randonneurId: String,
    val courriel: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
