package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.SignUpForHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.usecases.SignUpForHike
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade

// Réalisation de « S'inscrire à une randonnée » (UC 6.5). Voir la section 6.3 du document.
class SignUpForHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    notificationFacade: NotificationFacade,
    serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : SignUpForHike {

    private val envoi = EnvoiCourriel(notificationFacade, serviceCourriel)

    override fun signUpForHike(command: SignUpForHikeDto) {
        val maintenant = horloge.maintenant()
        val randonneur = membreFacade.trouverParCourriel(command.hikerEmail)
            ?: throw RegleMetierException("Randonneur inconnu.")
        val randonnee = randonneeFacade.trouverRandonnee(command.hikeId)

        // 1. Règles du randonneur : adhésion active et niveau + 1 (H2, H29)
        membreFacade.verifierPeutSInscrire(randonneur.id, randonnee.difficulte)

        // 2. Randonnées où il est déjà inscrit, pour vérifier les conflits d'horaire (H28)
        val autres = inscriptionFacade.randonneesActives(randonneur.id).map { randonneeFacade.trouverRandonnee(it) }

        // 3. Inscription confirmée ou en liste d'attente (règles dans la façade des inscriptions)
        val inscription = inscriptionFacade.inscrire(randonneur.id, randonnee, autres, maintenant)

        if (inscription.statut == StatutInscription.CONFIRMEE) {
            // 4a. La dernière place vient d'être prise : la randonnée devient complète
            if (inscriptionFacade.placesRestantes(randonnee) == 0)
                randonneeFacade.marquerComplete(randonnee.id, command.hikerEmail, maintenant)
            envoi.envoyer(randonneur.courriel, "Inscription confirmée",
                "Votre place à la randonnée « ${randonnee.titre} » est confirmée.")
        } else {
            // 4b. En liste d'attente : on indique la position
            val position = inscriptionFacade.position(inscription)
            envoi.envoyer(randonneur.courriel, "Liste d'attente",
                "La randonnée « ${randonnee.titre} » est complète. Vous êtes en liste d'attente, en position $position.")
        }
    }
}
