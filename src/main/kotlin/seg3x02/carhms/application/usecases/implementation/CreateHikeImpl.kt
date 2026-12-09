package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.CreateHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCcn
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import seg3x02.carhms.application.usecases.CreateHike

// Réalisation du cas d'utilisation. Vide pour l'instant (développement piloté par les tests) :
// les contrats doivent d'abord échouer. Implémentée à l'étape suivante.
class CreateHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade,
    private val serviceCcn: ServiceCcn,
    private val horloge: Horloge
) : CreateHike {
    override fun createHike(command: CreateHikeDto): String {
        TODO("À implémenter")
    }
}
