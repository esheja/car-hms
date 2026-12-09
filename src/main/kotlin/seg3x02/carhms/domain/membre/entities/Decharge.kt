package seg3x02.carhms.domain.membre.entities

import java.time.LocalDate

// Décharge acceptée à l'enregistrement. nomTuteur est rempli si le randonneur est mineur (H14).
data class Decharge(val dateAcceptation: LocalDate, val nomTuteur: String? = null)
