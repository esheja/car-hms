package seg3x02.carhms.domain.membre.entities

import seg3x02.carhms.domain.commun.RegleMetierException

// Racine de son propre agrégat. Un code ne sert qu'une seule fois (H13).
// utilise et randonneurId peuvent être donnés pour reconstruire un code lu dans la base (livrable 3).
class CodeInvitation(
    val code: String,
    utilise: Boolean = false,
    randonneurId: String? = null
) {
    var utilise: Boolean = utilise; private set
    var randonneurId: String? = randonneurId; private set

    fun utiliser(parRandonneurId: String) {
        if (utilise) throw RegleMetierException("Le code d'invitation est déjà utilisé.")
        utilise = true
        randonneurId = parRandonneurId
    }
}