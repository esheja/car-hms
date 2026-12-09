package seg3x02.carhms.domain.randonnee.entities

import java.time.LocalDateTime

// Une ligne de l'historique : qui a mis la randonnée à quel statut, et quand (D5).
data class ChangementStatut(
    val statut: StatutRandonnee,
    val auteur: String,
    val date: LocalDateTime,
    val motif: String? = null
)
