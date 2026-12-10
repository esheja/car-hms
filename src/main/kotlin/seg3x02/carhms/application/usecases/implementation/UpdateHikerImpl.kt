package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.dtos.queries.UpdateOwnProfileDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.usecases.UpdateHiker
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.membre.entities.ContactUrgence
import seg3x02.carhms.domain.membre.entities.ModificationProfil
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import seg3x02.carhms.domain.membre.facade.MembreFacade

// Réalisation de « Mettre à jour un randonneur » (UC 6.7) : par le randonneur lui-même
// ou par un administrateur. Voir la section 6.7 du document.
class UpdateHikerImpl(
    private val membreFacade: MembreFacade,
    private val identiteFacade: IdentiteFacade,
    private val horloge: Horloge
) : UpdateHiker {

    override fun updateOwnProfile(command: UpdateOwnProfileDto) {
        val maintenant = horloge.maintenant()

        // 1. Un randonneur modifie seulement son propre profil
        if (command.requesterEmail != command.hikerEmail)
            throw RegleMetierException("Un randonneur peut seulement modifier son propre profil.")
        val randonneur = membreFacade.trouverParCourriel(command.hikerEmail)
            ?: throw RegleMetierException("Randonneur inconnu.")

        // 2. Coordonnées et contact d'urgence (le niveau n'est pas dans le DTO : H24)
        val modif = ModificationProfil(
            courriel = command.newEmail,
            telephone = command.phone,
            adresse = command.address,
            contactUrgence = command.emergencyContact?.let { ContactUrgence(it.name, it.phone) }
        )
        membreFacade.modifierProfil(randonneur.id, modif, maintenant)

        // 3. Le courriel et le mot de passe servent aussi à se connecter : on met le compte à jour
        command.newEmail?.let { identiteFacade.changerCourriel(randonneur.compteId, it) }
        command.newPassword?.let { identiteFacade.changerMotDePasse(randonneur.compteId, it) }
    }

    override fun updateHikerAsAdmin(command: UpdateHikerAsAdminDto) {
        val maintenant = horloge.maintenant()

        // 1. Seul un administrateur peut utiliser cette commande
        if (!identiteFacade.estAdministrateur(command.adminEmail))
            throw RegleMetierException("Seul un administrateur peut utiliser cette commande.")
        val randonneur = membreFacade.trouverParCourriel(command.hikerEmail)
            ?: throw RegleMetierException("Randonneur inconnu.")

        // 2. Traduire le DTO. La Certification vérifie elle-même ses dates.
        val certification = command.certification?.let {
            Certification(it.certificateNumber, it.issueDate, it.expiryDate)
        }

        // 3. Appliquer seulement les champs donnés
        membreFacade.modifierParAdministrateur(
            randonneur.id,
            command.membershipStatus?.let { StatutAdhesion.depuisTexte(it) },
            command.skillLevel?.let { Niveau.depuisTexte(it) },
            certification,
            command.organizerLevel?.let { Niveau.depuisTexte(it) },
            maintenant
        )
    }
}
