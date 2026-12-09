package seg3x02.carhms.domain.rapport.entities

import java.time.LocalDate

// Résultat du rapport d'utilisation d'un sentier (objet-valeur, calculé à la demande).
data class RapportUtilisation(
    val sentierId: String,
    val debut: LocalDate,
    val fin: LocalDate,
    val nbRandonnees: Int,
    val nbParticipants: Int,
    val nbAnnulees: Int
)
