package seg3x02.carhms.infrastructure.persistance.sentier

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import seg3x02.carhms.domain.sentier.entities.Sentier
import seg3x02.carhms.domain.sentier.repositories.SentierRepository

// Adaptateur : réalise le dépôt du domaine avec la base de données.
@Repository
class SentierRepositoryJpa(private val jpa: SentierJpaRepository) : SentierRepository {

    override fun sauvegarder(sentier: Sentier): Sentier {
        jpa.save(versJpa(sentier))
        return sentier
    }

    override fun trouver(id: String): Sentier? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverTous(): List<Sentier> =
        jpa.findAll().map { versDomaine(it) }

    // Domaine -> table
    private fun versJpa(s: Sentier) = SentierJpa(
        s.id, s.nom, s.difficulte, s.saison, s.randonneePermise,
        s.trace.map { PointJpa(it.latitude, it.longitude) }.toMutableList()
    )

    // Table -> domaine
    private fun versDomaine(j: SentierJpa) = Sentier(
        j.id, j.nom, j.difficulte, j.saison, j.randonneePermise,
        j.trace.map { Coordonnee(it.latitude, it.longitude) }
    )
}