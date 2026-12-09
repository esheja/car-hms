package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.SignUpForHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.application.usecases.SignUpForHike

// Réalisation du cas d'utilisation. Vide pour l'instant (développement piloté par les tests) :
// les contrats doivent d'abord échouer. Implémentée à l'étape suivante.
class SignUpForHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val notificationFacade: NotificationFacade,
    private val serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : SignUpForHike {
    override fun signUpForHike(command: SignUpForHikeDto) {
        TODO("À implémenter")
    }
}
