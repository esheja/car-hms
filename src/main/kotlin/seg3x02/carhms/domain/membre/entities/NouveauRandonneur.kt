package seg3x02.carhms.domain.membre.entities

import seg3x02.carhms.domain.commun.Niveau
import java.time.LocalDate

// Informations entrées par le visiteur au moment de s'enregistrer.
data class NouveauRandonneur(
    val codeInvitation: String,
    val courriel: String,
    val nom: String,
    val telephone: String,
    val adresse: String,
    val dateNaissance: LocalDate,
    val contactUrgence: ContactUrgence,
    val niveau: Niveau,
    val dechargeAcceptee: Boolean,
    val nomTuteur: String? = null
)
