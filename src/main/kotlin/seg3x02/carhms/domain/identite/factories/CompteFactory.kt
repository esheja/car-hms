package seg3x02.carhms.domain.identite.factories

import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.entities.Role

interface CompteFactory {
    fun creerCompte(courriel: String, motDePasse: String, role: Role): Compte
}
