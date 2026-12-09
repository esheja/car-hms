package seg3x02.carhms.domain.randonnee.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand une randonnée est créée.
data class RandonneeCreee(
    val randonneeId: String,
    val organisateurId: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
