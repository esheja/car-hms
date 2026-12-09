package seg3x02.carhms.domain.meteo.entities

import java.time.LocalDate

// Prévision reçue du service météo pour le point de départ (objet-valeur, rien n'est stocké).
data class PrevisionMeteo(val date: LocalDate, val pluie: Boolean, val neige: Boolean) {
    fun mauvaisTemps(): Boolean = pluie || neige
}
