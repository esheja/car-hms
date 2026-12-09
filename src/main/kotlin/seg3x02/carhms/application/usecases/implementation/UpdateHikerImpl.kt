package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.dtos.queries.UpdateOwnProfileDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.application.usecases.UpdateHiker

// Réalisation du cas d'utilisation. Vide pour l'instant (développement piloté par les tests) :
// les contrats doivent d'abord échouer. Implémentée à l'étape suivante.
class UpdateHikerImpl(
    private val membreFacade: MembreFacade,
    private val identiteFacade: IdentiteFacade,
    private val horloge: Horloge
) : UpdateHiker {
    override fun updateOwnProfile(command: UpdateOwnProfileDto) {
        TODO("À implémenter")
    }

    override fun updateHikerAsAdmin(command: UpdateHikerAsAdminDto) {
        TODO("À implémenter")
    }
}
