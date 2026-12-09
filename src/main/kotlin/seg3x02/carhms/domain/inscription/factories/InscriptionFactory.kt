package seg3x02.carhms.domain.inscription.factories

import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import java.time.LocalDateTime

// Crée une inscription avec un nouvel id. Stub dans les tests pour l'instant.
interface InscriptionFactory {
    fun creerInscription(randonneeId: String, randonneurId: String, statut: StatutInscription, maintenant: LocalDateTime): Inscription
}
