package seg3x02.carhms.infrastructure.persistance.inscription

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository

// Adaptateur : réalise le dépôt des inscriptions avec la base de données.
@Repository
class InscriptionRepositoryJpa(private val jpa: InscriptionJpaRepository) : InscriptionRepository {

    override fun sauvegarder(inscription: Inscription): Inscription {
        jpa.save(InscriptionJpa(inscription.id, inscription.randonneeId, inscription.randonneurId,
            inscription.statut, inscription.dateInscription, inscription.dateAnnulation))
        return inscription
    }

    override fun trouver(id: String): Inscription? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverParRandonnee(randonneeId: String): List<Inscription> =
        jpa.findByRandonneeId(randonneeId).map { versDomaine(it) }

    override fun trouverParRandonneur(randonneurId: String): List<Inscription> =
        jpa.findByRandonneurId(randonneurId).map { versDomaine(it) }

    // Table -> domaine
    private fun versDomaine(j: InscriptionJpa) = Inscription(
        j.id, j.randonneeId, j.randonneurId, j.statut, j.dateInscription, j.dateAnnulation
    )
}