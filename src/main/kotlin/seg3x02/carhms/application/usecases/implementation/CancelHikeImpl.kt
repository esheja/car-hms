package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.CancelHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.usecases.CancelHike
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade

// Réalisation de « Annuler une randonnée » (UC 6.11). Voir la section 6.8 du document.
class CancelHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val identiteFacade: IdentiteFacade,
    notificationFacade: NotificationFacade,
    serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : CancelHike {

    private val envoi = EnvoiCourriel(notificationFacade, serviceCourriel)

    override fun cancelHike(command: CancelHikeDto) {
        val maintenant = horloge.maintenant()

        // 1. Qui annule ? Un administrateur, ou un randonneur (qui doit être l'organisateur : H10)
        val estAdministrateur = identiteFacade.estAdministrateur(command.actorEmail)
        val acteurId = if (estAdministrateur) null else membreFacade.trouverParCourriel(command.actorEmail)?.id

        // 2. La randonnée passe à « annulée » avec l'auteur et le motif
        randonneeFacade.annulerRandonnee(command.hikeId, acteurId, estAdministrateur,
            command.actorEmail, command.reason, maintenant)
        val randonnee = randonneeFacade.trouverRandonnee(command.hikeId)

        // 3. Toutes les inscriptions actives sont annulées et chaque personne reçoit le motif
        for (inscription in inscriptionFacade.annulerToutes(command.hikeId, maintenant)) {
            val randonneur = membreFacade.trouverRandonneur(inscription.randonneurId) ?: continue
            envoi.envoyer(randonneur.courriel, "Randonnée annulée",
                "La randonnée « ${randonnee.titre} » est annulée. Motif : ${command.reason}")
        }
    }
}
