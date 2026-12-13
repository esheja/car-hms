package seg3x02.carhms.infrastructure.persistance.sentier

import org.springframework.data.jpa.repository.JpaRepository

// Spring Data écrit les requêtes SQL (save, findById, findAll...) pour nous.
interface SentierJpaRepository : JpaRepository<SentierJpa, String>