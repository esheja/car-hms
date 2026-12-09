package seg3x02.carhms.domain.identite.repositories

import seg3x02.carhms.domain.identite.entities.Compte

interface CompteRepository {
    fun sauvegarder(compte: Compte): Compte
    fun trouver(id: String): Compte?
    fun trouverParCourriel(courriel: String): Compte?
}
