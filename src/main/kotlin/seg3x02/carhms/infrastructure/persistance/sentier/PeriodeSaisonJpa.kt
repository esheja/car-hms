package seg3x02.carhms.infrastructure.persistance.sentier

import jakarta.persistence.*
import seg3x02.carhms.domain.sentier.entities.Saison
import java.time.LocalDate

// Une ligne par saison configurée (été, hiver).
@Entity
@Table(name = "periodes_saison")
class PeriodeSaisonJpa(
    @Id
    @Enumerated(EnumType.STRING)
    var saison: Saison = Saison.ETE,
    var debut: LocalDate = LocalDate.now(),
    var fin: LocalDate = LocalDate.now()
)