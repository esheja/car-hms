package seg3x02.carhms.domain.inscription.entities

import seg3x02.carhms.domain.commun.RegleMetierException
import java.time.LocalDateTime

/**
 * Racine de l'agrégat Inscription (D2).
 * Elle garde seulement l'id de la randonnée et l'id du randonneur.
 * dateAnnulation peut être donnée pour reconstruire une inscription lue dans la base (livrable 3).
 */
class Inscription(
    val id: String,
    val randonneeId: String,
    val randonneurId: String,
    statutInitial: StatutInscription,
    val dateInscription: LocalDateTime,     // sert aussi à trier la liste d'attente (D4)
    dateAnnulation: LocalDateTime? = null
) {
    var statut: StatutInscription = statutInitial
        private set
    var dateAnnulation: LocalDateTime? = dateAnnulation
        private set

    // Une inscription active prend une place ou attend une place (H27).
    fun estActive(): Boolean = statut != StatutInscription.ANNULEE

    // Le premier en liste d'attente obtient une place.
    fun confirmer() {
        if (statut != StatutInscription.EN_ATTENTE)
            throw RegleMetierException("Seule une inscription en attente peut être confirmée.")
        statut = StatutInscription.CONFIRMEE
    }

    fun annuler(maintenant: LocalDateTime) {
        if (statut == StatutInscription.ANNULEE)
            throw RegleMetierException("L'inscription est déjà annulée.")
        statut = StatutInscription.ANNULEE
        dateAnnulation = maintenant
    }
}