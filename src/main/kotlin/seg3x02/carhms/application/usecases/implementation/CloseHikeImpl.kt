package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.CloseHikeDto
import seg3x02.carhms.application.dtos.queries.CompleteHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.usecases.CloseHike
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade

// Réalisation de « Fermer une randonnée » (UC 6.8) et de « Terminer une randonnée ».
// Les deux commandes sont lancées par le planificateur (H5). Voir la section 6.5 du document.
class CloseHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    notificationFacade: NotificationFacade,
    serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : CloseHike {

    private val envoi = EnvoiCourriel(notificationFacade, serviceCourriel)

    override fun closeHike(command: CloseHikeDto) {
        val maintenant = horloge.maintenant()

        // 1. La randonnée passe à « fermée » (vérifie le statut et la date limite)
        randonneeFacade.fermerRandonnee(command.hikeId, maintenant)
        val randonnee = randonneeFacade.trouverRandonnee(command.hikeId)

        // 2. Les inscriptions en liste d'attente sont annulées (H26), les confirmées restent
        val annulees = inscriptionFacade.annulerListeAttente(command.hikeId, maintenant)

        // 3. Chaque personne en attente est avertie
        for (inscription in annulees) {
            val randonneur = membreFacade.trouverRandonneur(inscription.randonneurId) ?: continue
            envoi.envoyer(randonneur.courriel, "Liste d'attente annulée",
                "Les inscriptions à la randonnée « ${randonnee.titre} » sont fermées. Votre place en liste d'attente est annulée.")
        }
    }

    override fun completeHike(command: CompleteHikeDto) {
        // La randonnée fermée et passée devient « terminée » (H4)
        randonneeFacade.terminerRandonnee(command.hikeId, horloge.maintenant())
    }
}
