package seg3x02.carhms.application.services

import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import java.time.LocalDate

// Service météo externe. Lance une exception s'il est indisponible.
interface ServiceMeteo {
    fun prevision(lieu: Coordonnee, date: LocalDate): PrevisionMeteo
}
