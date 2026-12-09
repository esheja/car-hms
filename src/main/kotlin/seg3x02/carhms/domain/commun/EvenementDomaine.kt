package seg3x02.carhms.domain.commun

import java.time.LocalDateTime
import java.util.UUID

// Tous les événements de domaine ont un identifiant et l'heure où ils ont eu lieu.
interface EvenementDomaine {
    val id: UUID
    val date: LocalDateTime
}
