package seg3x02.carhms.domain.sentier.entities

import java.time.LocalDate

// Racine qui garde les périodes de l'été et de l'hiver (0..2 périodes).
class ConfigurationSaisons {
    private val periodes = mutableMapOf<Saison, PeriodeSaison>()

    // Lecture seulement, pour sauvegarder la configuration (livrable 3).
    val toutesLesPeriodes: List<PeriodeSaison> get() = periodes.values.toList()

    // Remplace la période de cette saison.
    fun modifierPeriode(periode: PeriodeSaison) {
        periodes[periode.saison] = periode
    }

    // « Toute l'année » est toujours ouvert. Sinon, la date doit être dans la période.
    fun estOuvert(saison: Saison, date: LocalDate): Boolean {
        if (saison == Saison.TOUTE_ANNEE) return true
        return periodes[saison]?.contient(date) ?: false
    }
}