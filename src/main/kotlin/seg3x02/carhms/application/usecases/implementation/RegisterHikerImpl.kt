package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.RegisterHikerDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.usecases.RegisterHiker
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.identite.entities.Role
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.membre.entities.ContactUrgence
import seg3x02.carhms.domain.membre.entities.NouveauRandonneur
import seg3x02.carhms.domain.membre.facade.MembreFacade

// Réalisation de « S'enregistrer » (UC 6.1). Voir la section 6.6 du document.
class RegisterHikerImpl(
    private val membreFacade: MembreFacade,
    private val identiteFacade: IdentiteFacade,
    private val horloge: Horloge
) : RegisterHiker {

    override fun registerHiker(command: RegisterHikerDto) {
        val maintenant = horloge.maintenant()

        // 1. Traduire le DTO dans le vocabulaire du domaine
        val infos = NouveauRandonneur(
            command.invitationCode, command.email, command.fullName, command.phone, command.address,
            command.birthDate, ContactUrgence(command.emergencyContact.name, command.emergencyContact.phone),
            Niveau.depuisTexte(command.skillLevel), command.waiverAccepted, command.legalGuardianName
        )

        // 2. On vérifie tout AVANT de créer quoi que ce soit (code, champs, décharge, tuteur)
        membreFacade.verifierEnregistrement(infos, maintenant)

        // 3. Le compte de connexion (Identité), puis le randonneur (Membres)
        val compteId = identiteFacade.creerCompte(command.email, command.password, Role.RANDONNEUR)
        membreFacade.enregistrerRandonneur(infos, compteId, maintenant)
    }
}
