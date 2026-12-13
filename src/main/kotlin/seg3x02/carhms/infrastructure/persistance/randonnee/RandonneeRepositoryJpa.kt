package seg3x02.carhms.infrastructure.persistance.randonnee

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.randonnee.entities.ChangementStatut
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository

// Adaptateur : réalise le dépôt des randonnées avec la base de données.
// L'agrégat est toujours sauvegardé au complet, avec son historique.
@Repository
class RandonneeRepositoryJpa(private val jpa: RandonneeJpaRepository) : RandonneeRepository {

    override fun sauvegarder(randonnee: Randonnee): Randonnee {
        jpa.save(versJpa(randonnee))
        return randonnee
    }

    override fun trouver(id: String): Randonnee? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverToutes(): List<Randonnee> =
        jpa.findAll().map { versDomaine(it) }

    override fun trouverParOrganisateur(organisateurId: String): List<Randonnee> =
        jpa.findByOrganisateurId(organisateurId).map { versDomaine(it) }

    // Domaine -> table
    private fun versJpa(r: Randonnee) = RandonneeJpa(
        id = r.id,
        titre = r.titre,
        description = r.description,
        sentierId = r.sentierId,
        organisateurId = r.organisateurId,
        debut = r.debut,
        dureeMinutes = r.dureeMinutes,
        dateLimite = r.dateLimite,
        capacite = r.capacite,
        difficulte = r.difficulte,
        statut = r.statut,
        rappelEnvoye = r.rappelEnvoye,
        motifAnnulation = r.motifAnnulation,
        historique = r.historique.map { ChangementStatutJpa(it.statut, it.auteur, it.date, it.motif) }.toMutableList()
    )

    // Table -> domaine
    private fun versDomaine(j: RandonneeJpa) = Randonnee(
        id = j.id,
        titre = j.titre,
        description = j.description,
        sentierId = j.sentierId,
        organisateurId = j.organisateurId,
        debut = j.debut,
        dureeMinutes = j.dureeMinutes,
        dateLimite = j.dateLimite,
        capacite = j.capacite,
        difficulte = j.difficulte,
        statutInitial = j.statut,
        rappelEnvoye = j.rappelEnvoye,
        motifAnnulation = j.motifAnnulation,
        historique = j.historique.map { ChangementStatut(it.statut, it.auteur, it.date, it.motif) }
    )
}