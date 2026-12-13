package seg3x02.carhms.infrastructure.persistance.randonnee

import org.springframework.data.jpa.repository.JpaRepository

interface RandonneeJpaRepository : JpaRepository<RandonneeJpa, String> {
    fun findByOrganisateurId(organisateurId: String): List<RandonneeJpa>
}