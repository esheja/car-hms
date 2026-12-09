package seg3x02.carhms.domain.randonnee.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand le rappel d'une randonnée est envoyé.
data class RappelEnvoye(
    val randonneeId: String,
    val avecAvertissementMeteo: Boolean,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
