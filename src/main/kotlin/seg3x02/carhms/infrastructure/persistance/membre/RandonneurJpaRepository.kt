package seg3x02.carhms.infrastructure.persistance.membre

import org.springframework.data.jpa.repository.JpaRepository

interface RandonneurJpaRepository : JpaRepository<RandonneurJpa, String> {
    fun findByCourriel(courriel: String): RandonneurJpa?
}