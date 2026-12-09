package seg3x02.carhms.domain.membre.entities

// Ce qu'un randonneur peut changer lui-même. Le niveau n'est PAS là (H24).
// Un champ null veut dire « ne pas changer ».
data class ModificationProfil(
    val courriel: String? = null,
    val telephone: String? = null,
    val adresse: String? = null,
    val contactUrgence: ContactUrgence? = null
)
