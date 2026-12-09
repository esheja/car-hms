package seg3x02.carhms.domain.membre.factories

import seg3x02.carhms.domain.membre.entities.NouveauRandonneur
import seg3x02.carhms.domain.membre.entities.Randonneur
import java.time.LocalDate

// Crée un randonneur avec un nouvel id et sa décharge. Stub dans les tests pour l'instant.
interface RandonneurFactory {
    fun creerRandonneur(infos: NouveauRandonneur, compteId: String, aujourdHui: LocalDate): Randonneur
}
