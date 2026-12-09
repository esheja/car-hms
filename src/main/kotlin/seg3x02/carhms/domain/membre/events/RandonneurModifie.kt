package seg3x02.carhms.domain.membre.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand le profil, le niveau, l'adhésion ou la certification change.
data class RandonneurModifie(
    val randonneurId: String,
    val changement: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
