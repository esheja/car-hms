package seg3x02.carhms.domain.randonnee.entities

import java.time.LocalDateTime

// Les informations entrées par l'organisateur pour créer une randonnée.
data class NouvelleRandonnee(
    val titre: String,
    val description: String,
    val sentierId: String,
    val organisateurId: String,
    val debut: LocalDateTime,
    val dureeMinutes: Int,
    val dateLimite: LocalDateTime,
    val capacite: Int
)
