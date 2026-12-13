package seg3x02.carhms.infrastructure.persistance.identite

import org.springframework.data.jpa.repository.JpaRepository

interface CompteJpaRepository : JpaRepository<CompteJpa, String> {
    // Spring écrit la requête à partir du nom : SELECT ... WHERE courriel = ?
    fun findByCourriel(courriel: String): CompteJpa?
}