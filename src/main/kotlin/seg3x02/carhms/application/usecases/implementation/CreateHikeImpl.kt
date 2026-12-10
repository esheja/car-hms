package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.CreateHikeDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCcn
import seg3x02.carhms.application.usecases.CreateHike
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.randonnee.entities.NouvelleRandonnee
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade

// Réalisation de « Créer une randonnée » (UC 6.10). Voir la section 6.1 du document.
class CreateHikeImpl(
    private val randonneeFacade: RandonneeFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade,
    private val serviceCcn: ServiceCcn,
    private val horloge: Horloge
) : CreateHike {

    override fun createHike(command: CreateHikeDto): String {
        val maintenant = horloge.maintenant()
        val jour = command.startDateTime.toLocalDate()

        // 1. Mettre à jour la copie locale des sentiers. Si la CCN ne répond pas,
        //    on garde simplement la dernière copie (H17).
        try {
            sentierFacade.synchroniser(serviceCcn.recupererSentiers())
        } catch (e: Exception) {
            // copie locale utilisée
        }

        // 2. Le sentier doit exister, être permis et ouvert à cette date (H19)
        val sentier = sentierFacade.verifierDisponible(command.trailId, jour)

        // 3. L'organisateur doit pouvoir diriger cette difficulté à cette date (H1, H16, H29)
        val organisateur = membreFacade.trouverParCourriel(command.organizerEmail)
            ?: throw RegleMetierException("Organisateur inconnu.")
        membreFacade.verifierPeutDiriger(organisateur.id, sentier.difficulte, jour)

        // 4. La façade des randonnées vérifie ses propres règles (H7, H28...) et crée la randonnée
        val infos = NouvelleRandonnee(
            command.title, command.description, sentier.id, organisateur.id,
            command.startDateTime, command.expectedDurationMinutes, command.registrationDeadline, command.capacity
        )
        return randonneeFacade.creerRandonnee(infos, sentier.difficulte, command.organizerEmail, maintenant)
    }
}
