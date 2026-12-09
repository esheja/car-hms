package seg3x02.carhms.domain.rapport.facade

import seg3x02.carhms.domain.rapport.entities.RapportUtilisation
import java.time.LocalDate

interface RapportFacade {
    fun genererRapport(sentierId: String, debut: LocalDate, fin: LocalDate): RapportUtilisation
}
