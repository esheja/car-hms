package seg3x02.carhms.domain.meteo.facade.implementation

import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo
import seg3x02.carhms.domain.meteo.facade.MeteoFacade

class MeteoFacadeImpl : MeteoFacade {
    override fun avertissement(prevision: PrevisionMeteo?): String? {
        // Pas de prévision (service indisponible) : pas d'avertissement
        if (prevision == null || !prevision.mauvaisTemps()) return null
        val quoi = if (prevision.pluie && prevision.neige) "de la pluie et de la neige"
                   else if (prevision.pluie) "de la pluie" else "de la neige"
        return "Avertissement météo : $quoi est prévue au point de départ."
    }
}
