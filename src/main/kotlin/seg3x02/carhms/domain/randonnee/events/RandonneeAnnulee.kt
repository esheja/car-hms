package seg3x02.carhms.domain.randonnee.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand une randonnée est annulée.
data class RandonneeAnnulee(
    val randonneeId: String,
    val auteur: String,
    val motif: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
