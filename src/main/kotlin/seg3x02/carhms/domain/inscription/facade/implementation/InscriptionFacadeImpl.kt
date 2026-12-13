package seg3x02.carhms.domain.inscription.facade.implementation

import seg3x02.carhms.domain.commun.EmetteurEvenements
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.events.InscriptionAnnulee
import seg3x02.carhms.domain.inscription.events.InscriptionConfirmee
import seg3x02.carhms.domain.inscription.events.InscriptionEnAttente
import seg3x02.carhms.domain.inscription.events.InscriptionPromue
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.inscription.factories.InscriptionFactory
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository
import seg3x02.carhms.domain.inscription.services.ServiceInscription
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import java.time.LocalDateTime

class InscriptionFacadeImpl(
    private val inscriptionRepository: InscriptionRepository,
    private val inscriptionFactory: InscriptionFactory,
    private val emetteur: EmetteurEvenements
) : InscriptionFacade {

    private val service = ServiceInscription(inscriptionRepository)

    override fun inscrire(
        randonneurId: String, randonnee: Randonnee,
        autresRandonnees: List<Randonnee>, maintenant: LocalDateTime
    ): Inscription {
        // 1. La randonnée doit encore accepter les inscriptions
        if (!randonnee.accepteInscriptions(maintenant))
            throw RegleMetierException("La randonnée n'accepte plus d'inscriptions.")
        // 2. L'organisateur ne s'inscrit pas à sa propre randonnée (H11)
        if (randonnee.organisateurId == randonneurId)
            throw RegleMetierException("L'organisateur ne peut pas s'inscrire à sa propre randonnée.")
        // 3. Une seule inscription active par randonnée (H27)
        val dejaInscrit = inscriptionRepository.trouverParRandonnee(randonnee.id)
            .any { it.randonneurId == randonneurId && it.estActive() }
        if (dejaInscrit) throw RegleMetierException("Le randonneur est déjà inscrit à cette randonnée.")
        // 4. Pas deux randonnées en même temps (H28)
        if (autresRandonnees.any { it.id != randonnee.id && it.chevauche(randonnee) })
            throw RegleMetierException("Conflit d'horaire avec une autre randonnée.")

        // 5. Confirmée s'il reste une place, sinon en liste d'attente
        val statut = if (service.placesRestantes(randonnee) > 0) StatutInscription.CONFIRMEE
                     else StatutInscription.EN_ATTENTE
        val inscription = inscriptionFactory.creerInscription(randonnee.id, randonneurId, statut, maintenant)
        inscriptionRepository.sauvegarder(inscription)

        // 6. Événement selon le résultat
        if (statut == StatutInscription.CONFIRMEE)
            emetteur.emettre(InscriptionConfirmee(inscription.id, randonnee.id, randonneurId, maintenant))
        else
            emetteur.emettre(InscriptionEnAttente(inscription.id, randonnee.id, randonneurId, service.position(inscription), maintenant))
        return inscription
    }

    override fun annulerInscription(
        inscriptionId: String, randonneurId: String,
        randonnee: Randonnee, maintenant: LocalDateTime
    ): Inscription? {
        val inscription = inscriptionRepository.trouver(inscriptionId)
            ?: throw RegleMetierException("Inscription inconnue.")
        // Seulement sa propre inscription
        if (inscription.randonneurId != randonneurId)
            throw RegleMetierException("On ne peut pas annuler l'inscription d'un autre randonneur.")
        // Seulement avant la date limite et avant la fermeture
        if (!randonnee.accepteInscriptions(maintenant))
            throw RegleMetierException("Il est trop tard pour annuler cette inscription.")

        val etaitConfirmee = inscription.statut == StatutInscription.CONFIRMEE
        inscription.annuler(maintenant)
        inscriptionRepository.sauvegarder(inscription)
        emetteur.emettre(InscriptionAnnulee(inscription.id, randonnee.id, randonneurId, maintenant))

        // Si une place se libère, le premier en attente la prend (H6)
        if (!etaitConfirmee) return null
        val premier = service.listeAttente(randonnee.id).firstOrNull() ?: return null
        premier.confirmer()
        inscriptionRepository.sauvegarder(premier)
        emetteur.emettre(InscriptionPromue(premier.id, randonnee.id, premier.randonneurId, maintenant))
        return premier
    }

    override fun annulerListeAttente(randonneeId: String, maintenant: LocalDateTime): List<Inscription> =
        annulerSi(randonneeId, maintenant) { it.statut == StatutInscription.EN_ATTENTE }

    override fun annulerToutes(randonneeId: String, maintenant: LocalDateTime): List<Inscription> =
        annulerSi(randonneeId, maintenant) { it.estActive() }

    override fun trouverInscription(id: String): Inscription? = inscriptionRepository.trouver(id)

    override fun inscriptionsConfirmees(randonneeId: String): List<Inscription> = service.confirmees(randonneeId)

    override fun position(inscription: Inscription): Int = service.position(inscription)

    override fun placesRestantes(randonnee: Randonnee): Int = service.placesRestantes(randonnee)

    override fun randonneesActives(randonneurId: String): List<String> =
        inscriptionRepository.trouverParRandonneur(randonneurId).filter { it.estActive() }.map { it.randonneeId }
    override fun inscriptionsActives(randonneurId: String): List<Inscription> =
        inscriptionRepository.trouverParRandonneur(randonneurId).filter { it.estActive() }

    // Annule toutes les inscriptions de la randonnée qui respectent la condition.
    private fun annulerSi(randonneeId: String, maintenant: LocalDateTime, condition: (Inscription) -> Boolean): List<Inscription> {
        val aAnnuler = inscriptionRepository.trouverParRandonnee(randonneeId).filter(condition)
        for (inscription in aAnnuler) {
            inscription.annuler(maintenant)
            inscriptionRepository.sauvegarder(inscription)
            emetteur.emettre(InscriptionAnnulee(inscription.id, randonneeId, inscription.randonneurId, maintenant))
        }
        return aAnnuler
    }
}
