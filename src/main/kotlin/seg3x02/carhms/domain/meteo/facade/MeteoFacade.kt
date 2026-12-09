package seg3x02.carhms.domain.meteo.facade

import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo

interface MeteoFacade {
    // Texte d'avertissement à ajouter au rappel, ou null s'il n'en faut pas (H21).
    fun avertissement(prevision: PrevisionMeteo?): String?
}
