package seg3x02.carhms.domain.identite.factories

import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.entities.Role

interface CompteFactory {
    // Le mot de passe arrive déjà haché (par HacheurMotDePasse).
    fun creerCompte(courriel: String, motDePasseHache: String, role: Role): Compte
}