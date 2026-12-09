package seg3x02.carhms.domain.inscription.services

import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository
import seg3x02.carhms.domain.randonnee.entities.Randonnee

/**
 * Service de domaine (D3) : la randonnée ne connaît pas ses inscriptions,
 * donc c'est ce service qui compte les places et gère l'ordre de la liste d'attente.
 * Il n'a pas d'état.
 */
class ServiceInscription(private val inscriptionRepository: InscriptionRepository) {

    fun confirmees(randonneeId: String): List<Inscription> =
        inscriptionRepository.trouverParRandonnee(randonneeId)
            .filter { it.statut == StatutInscription.CONFIRMEE }

    // Liste d'attente triée par heure d'inscription : premier arrivé, premier servi (D4).
    fun listeAttente(randonneeId: String): List<Inscription> =
        inscriptionRepository.trouverParRandonnee(randonneeId)
            .filter { it.statut == StatutInscription.EN_ATTENTE }
            .sortedBy { it.dateInscription }

    fun placesRestantes(randonnee: Randonnee): Int =
        maxOf(0, randonnee.capacite - confirmees(randonnee.id).size)

    // Position calculée (1 = premier). 0 si l'inscription n'est pas en attente.
    fun position(inscription: Inscription): Int =
        listeAttente(inscription.randonneeId).indexOfFirst { it.id == inscription.id } + 1
}
