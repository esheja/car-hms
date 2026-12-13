package seg3x02.carhms.infrastructure.persistance.inscription

import org.springframework.data.jpa.repository.JpaRepository

interface InscriptionJpaRepository : JpaRepository<InscriptionJpa, String> {
    // Spring écrit les requêtes à partir des noms des méthodes.
    fun findByRandonneeId(randonneeId: String): List<InscriptionJpa>
    fun findByRandonneurId(randonneurId: String): List<InscriptionJpa>
}