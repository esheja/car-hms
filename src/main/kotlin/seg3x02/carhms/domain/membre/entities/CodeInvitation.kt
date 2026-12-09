package seg3x02.carhms.domain.membre.entities

import seg3x02.carhms.domain.commun.RegleMetierException

// Racine de son propre agrégat. Un code ne sert qu'une seule fois (H13).
class CodeInvitation(val code: String) {
    var utilise: Boolean = false; private set
    var randonneurId: String? = null; private set

    fun utiliser(parRandonneurId: String) {
        if (utilise) throw RegleMetierException("Le code d'invitation est déjà utilisé.")
        utilise = true
        randonneurId = parRandonneurId
    }
}
