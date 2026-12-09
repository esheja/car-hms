package seg3x02.carhms.domain.inscription.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand le randonneur est mis en liste d'attente.
data class InscriptionEnAttente(
    val inscriptionId: String,
    val randonneeId: String,
    val randonneurId: String,
    val position: Int,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
