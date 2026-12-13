package seg3x02.carhms.infrastructure.persistance.membre

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.membre.entities.ContactUrgence
import seg3x02.carhms.domain.membre.entities.Decharge
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.repositories.RandonneurRepository

// Adaptateur : réalise le dépôt des randonneurs avec la base de données.
@Repository
class RandonneurRepositoryJpa(private val jpa: RandonneurJpaRepository) : RandonneurRepository {

    override fun sauvegarder(randonneur: Randonneur): Randonneur {
        jpa.save(versJpa(randonneur))
        return randonneur
    }

    override fun trouver(id: String): Randonneur? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverParCourriel(courriel: String): Randonneur? =
        jpa.findByCourriel(courriel)?.let { versDomaine(it) }

    // Domaine -> table : les objets-valeurs sont mis à plat
    private fun versJpa(r: Randonneur) = RandonneurJpa(
        id = r.id,
        compteId = r.compteId,
        courriel = r.courriel,
        nom = r.nom,
        telephone = r.telephone,
        adresse = r.adresse,
        dateNaissance = r.dateNaissance,
        contactNom = r.contactUrgence.nom,
        contactTelephone = r.contactUrgence.telephone,
        dechargeDate = r.decharge.dateAcceptation,
        dechargeTuteur = r.decharge.nomTuteur,
        niveau = r.niveau,
        codeInvitation = r.codeInvitation,
        adhesion = r.adhesion,
        certificationNumero = r.certification?.numero,
        certificationDelivrance = r.certification?.dateDelivrance,
        certificationExpiration = r.certification?.dateExpiration,
        niveauOrganisateur = r.niveauOrganisateur
    )

    // Table -> domaine : on reconstruit les objets-valeurs
    private fun versDomaine(j: RandonneurJpa): Randonneur {
        // La certification existe seulement si ses trois colonnes sont remplies
        val numero = j.certificationNumero
        val delivrance = j.certificationDelivrance
        val expiration = j.certificationExpiration
        val certification =
            if (numero != null && delivrance != null && expiration != null)
                Certification(numero, delivrance, expiration)
            else null

        return Randonneur(
            id = j.id,
            compteId = j.compteId,
            courriel = j.courriel,
            nom = j.nom,
            telephone = j.telephone,
            adresse = j.adresse,
            dateNaissance = j.dateNaissance,
            contactUrgence = ContactUrgence(j.contactNom, j.contactTelephone),
            decharge = Decharge(j.dechargeDate, j.dechargeTuteur),
            niveau = j.niveau,
            codeInvitation = j.codeInvitation,
            adhesion = j.adhesion,
            certification = certification,
            niveauOrganisateur = j.niveauOrganisateur
        )
    }
}