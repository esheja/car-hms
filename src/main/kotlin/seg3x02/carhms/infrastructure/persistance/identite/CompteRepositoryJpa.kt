package seg3x02.carhms.infrastructure.persistance.identite

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.repositories.CompteRepository

// Adaptateur : réalise le dépôt des comptes avec la base de données.
@Repository
class CompteRepositoryJpa(private val jpa: CompteJpaRepository) : CompteRepository {

    override fun sauvegarder(compte: Compte): Compte {
        jpa.save(CompteJpa(compte.id, compte.courriel, compte.motDePasseHache, compte.role))
        return compte
    }

    override fun trouver(id: String): Compte? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverParCourriel(courriel: String): Compte? =
        jpa.findByCourriel(courriel)?.let { versDomaine(it) }

    // Table -> domaine
    private fun versDomaine(j: CompteJpa) = Compte(j.id, j.courriel, j.motDePasseHache, j.role)
}