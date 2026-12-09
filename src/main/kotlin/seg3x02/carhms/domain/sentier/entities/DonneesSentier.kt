package seg3x02.carhms.domain.sentier.entities

import seg3x02.carhms.domain.commun.Niveau

// Données d'un sentier déjà traduites dans notre vocabulaire (couche anticorruption avec la CCN).
data class DonneesSentier(
    val id: String,
    val nom: String,
    val difficulte: Niveau,
    val saison: Saison,
    val randonneePermise: Boolean,
    val trace: List<Coordonnee>
)
