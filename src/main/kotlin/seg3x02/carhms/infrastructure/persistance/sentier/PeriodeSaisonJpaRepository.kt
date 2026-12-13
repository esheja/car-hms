package seg3x02.carhms.infrastructure.persistance.sentier

import org.springframework.data.jpa.repository.JpaRepository
import seg3x02.carhms.domain.sentier.entities.Saison

interface PeriodeSaisonJpaRepository : JpaRepository<PeriodeSaisonJpa, Saison>