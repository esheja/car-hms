package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import seg3x02.carhms.application.usecases.BrowseHikes

// Réalisation du cas d'utilisation. Vide pour l'instant (développement piloté par les tests) :
// les contrats doivent d'abord échouer. Implémentée à l'étape suivante.
class BrowseHikesImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade
) : BrowseHikes {
    override fun browseHikes(query: BrowseHikesQueryDto): List<HikeSummaryDto> {
        TODO("À implémenter")
    }
}
