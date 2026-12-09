package seg3x02.carhms.domain.membre.entities

import seg3x02.carhms.domain.commun.RegleMetierException
import java.time.LocalDate

// Certification de chef de randonnée. Objet-valeur qui se vérifie lui-même à la création.
data class Certification(
    val numero: String,
    val dateDelivrance: LocalDate,
    val dateExpiration: LocalDate
) {
    init {
        if (dateExpiration.isBefore(dateDelivrance))
            throw RegleMetierException("La date d'expiration est avant la date de délivrance.")
    }

    // Vraie si la certification est encore bonne à cette date (H16).
    fun estValideLe(date: LocalDate): Boolean = !date.isBefore(dateDelivrance) && !date.isAfter(dateExpiration)
}
