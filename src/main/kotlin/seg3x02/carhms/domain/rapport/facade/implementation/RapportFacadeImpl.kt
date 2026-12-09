package seg3x02.carhms.domain.rapport.facade.implementation

import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository
import seg3x02.carhms.domain.rapport.entities.RapportUtilisation
import seg3x02.carhms.domain.rapport.facade.RapportFacade
import java.time.LocalDate

// Le rapport lit seulement les données des sous-domaines cœur, il ne modifie rien.
class RapportFacadeImpl(
    private val randonneeRepository: RandonneeRepository,
    private val inscriptionRepository: InscriptionRepository
) : RapportFacade {

    override fun genererRapport(sentierId: String, debut: LocalDate, fin: LocalDate): RapportUtilisation {
        if (fin.isBefore(debut)) throw RegleMetierException("La date de fin est avant la date de début.")

        // Randonnées de ce sentier pendant la période
        val randonnees = randonneeRepository.trouverToutes().filter {
            it.sentierId == sentierId && !it.debut.toLocalDate().isBefore(debut) && !it.debut.toLocalDate().isAfter(fin)
        }
        // Une randonnée « tenue » est une randonnée terminée (H4)
        val tenues = randonnees.filter { it.statut == StatutRandonnee.TERMINEE }
        val participants = tenues.sumOf { r ->
            inscriptionRepository.trouverParRandonnee(r.id).count { it.statut == StatutInscription.CONFIRMEE }
        }
        val annulees = randonnees.count { it.statut == StatutRandonnee.ANNULEE }

        return RapportUtilisation(sentierId, debut, fin, tenues.size, participants, annulees)
    }
}
