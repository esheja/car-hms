package seg3x02.carhms.domain.sentier.entities

import java.time.LocalDate

// Dates de début et de fin d'une saison, configurées par un administrateur (D8).
data class PeriodeSaison(val saison: Saison, val debut: LocalDate, val fin: LocalDate) {
    fun contient(date: LocalDate): Boolean = !date.isBefore(debut) && !date.isAfter(fin)
}
