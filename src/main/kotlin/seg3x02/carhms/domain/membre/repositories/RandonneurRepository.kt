package seg3x02.carhms.domain.membre.repositories

import seg3x02.carhms.domain.membre.entities.Randonneur

interface RandonneurRepository {
    fun sauvegarder(randonneur: Randonneur): Randonneur
    fun trouver(id: String): Randonneur?
    fun trouverParCourriel(courriel: String): Randonneur?
}
