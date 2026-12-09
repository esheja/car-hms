package seg3x02.carhms.domain.randonnee.repositories

import seg3x02.carhms.domain.randonnee.entities.Randonnee

// Garde et retrouve les randonnées. L'agrégat est toujours sauvegardé au complet.
interface RandonneeRepository {
    fun sauvegarder(randonnee: Randonnee): Randonnee
    fun trouver(id: String): Randonnee?
    fun trouverToutes(): List<Randonnee>
    fun trouverParOrganisateur(organisateurId: String): List<Randonnee>
}
