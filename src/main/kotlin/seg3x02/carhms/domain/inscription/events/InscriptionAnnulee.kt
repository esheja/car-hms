package seg3x02.carhms.domain.inscription.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand une inscription est annulée.
data class InscriptionAnnulee(
    val inscriptionId: String,
    val randonneeId: String,
    val randonneurId: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
