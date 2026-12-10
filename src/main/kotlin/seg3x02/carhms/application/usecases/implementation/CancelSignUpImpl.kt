package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.CancelSignUpDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.usecases.CancelSignUp
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade

// Réalisation de « Annuler une inscription » (UC 6.6). Voir la section 6.4 du document.
class CancelSignUpImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    notificationFacade: NotificationFacade,
    serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : CancelSignUp {

    private val envoi = EnvoiCourriel(notificationFacade, serviceCourriel)

    override fun cancelSignUp(command: CancelSignUpDto) {
        val maintenant = horloge.maintenant()
        val randonneur = membreFacade.trouverParCourriel(command.hikerEmail)
            ?: throw RegleMetierException("Randonneur inconnu.")
        val inscription = inscriptionFacade.trouverInscription(command.registrationId)
            ?: throw RegleMetierException("Inscription inconnue.")
        val randonnee = randonneeFacade.trouverRandonnee(inscription.randonneeId)

        // 1. Annulation (propriétaire, date limite...) et promotion du premier en attente (H6)
        val promue = inscriptionFacade.annulerInscription(inscription.id, randonneur.id, randonnee, maintenant)
        envoi.envoyer(randonneur.courriel, "Inscription annulée",
            "Votre inscription à la randonnée « ${randonnee.titre} » est annulée.")

        if (promue != null) {
            // 2a. Le premier en liste d'attente reçoit la place
            val promu = membreFacade.trouverRandonneur(promue.randonneurId)
            if (promu != null) envoi.envoyer(promu.courriel, "Place confirmée",
                "Une place s'est libérée : votre inscription à « ${randonnee.titre} » est confirmée.")
        } else if (randonnee.statut == StatutRandonnee.COMPLETE && inscriptionFacade.placesRestantes(randonnee) > 0) {
            // 2b. Personne n'attendait : la randonnée redevient ouverte (H6)
            randonneeFacade.rouvrir(randonnee.id, command.hikerEmail, maintenant)
        }
    }
}
