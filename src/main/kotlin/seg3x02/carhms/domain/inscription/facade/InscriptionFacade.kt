package seg3x02.carhms.domain.inscription.facade

import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import java.time.LocalDateTime

// Ce que le sous-domaine Inscriptions offre à la couche application.
interface InscriptionFacade {
    // autresRandonnees : les randonnées où le randonneur est déjà inscrit (pour H28).
    fun inscrire(randonneurId: String, randonnee: Randonnee, autresRandonnees: List<Randonnee>, maintenant: LocalDateTime): Inscription
    // Retourne l'inscription qui a reçu la place libérée, s'il y en a une.
    fun annulerInscription(inscriptionId: String, randonneurId: String, randonnee: Randonnee, maintenant: LocalDateTime): Inscription?
    // À la fermeture : on annule les inscriptions en attente (H26).
    fun annulerListeAttente(randonneeId: String, maintenant: LocalDateTime): List<Inscription>
    // À l'annulation d'une randonnée : on annule tout.
    fun annulerToutes(randonneeId: String, maintenant: LocalDateTime): List<Inscription>
    fun trouverInscription(id: String): Inscription?
    fun inscriptionsConfirmees(randonneeId: String): List<Inscription>
    fun position(inscription: Inscription): Int
    fun placesRestantes(randonnee: Randonnee): Int
    // Ids des randonnées où le randonneur a une inscription active.
    fun randonneesActives(randonneurId: String): List<String>
    // Toutes les inscriptions actives d'un randonneur (pour « Mes inscriptions »).
    fun inscriptionsActives(randonneurId: String): List<Inscription>
}
