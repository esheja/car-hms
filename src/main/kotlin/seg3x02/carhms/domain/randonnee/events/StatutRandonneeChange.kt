package seg3x02.carhms.domain.randonnee.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import java.time.LocalDateTime
import java.util.UUID

// Émis quand le statut d'une randonnée change.
data class StatutRandonneeChange(
    val randonneeId: String,
    val statut: StatutRandonnee,
    val auteur: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
