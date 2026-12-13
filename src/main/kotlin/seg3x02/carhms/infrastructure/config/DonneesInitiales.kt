package seg3x02.carhms.infrastructure.config

import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import seg3x02.carhms.application.dtos.queries.CertificationDto
import seg3x02.carhms.application.dtos.queries.EmergencyContactDto
import seg3x02.carhms.application.dtos.queries.RegisterHikerDto
import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.usecases.RegisterHiker
import seg3x02.carhms.application.usecases.UpdateHiker
import seg3x02.carhms.domain.identite.entities.Role
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.identite.repositories.CompteRepository
import seg3x02.carhms.domain.membre.entities.CodeInvitation
import seg3x02.carhms.domain.membre.repositories.CodeInvitationRepository
import seg3x02.carhms.domain.sentier.entities.PeriodeSaison
import seg3x02.carhms.domain.sentier.entities.Saison
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import java.time.LocalDate

/**
 * Crée les données de test au premier démarrage (comptes, codes d'invitation, saisons).
 * Les comptes sont listés dans le README.
 */
@Component
class DonneesInitiales(
    private val comptes: CompteRepository,
    private val codes: CodeInvitationRepository,
    private val identiteFacade: IdentiteFacade,
    private val sentierFacade: SentierFacade,
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker
) : CommandLineRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(vararg args: String?) {
        // Déjà fait ? On ne recrée rien.
        if (comptes.trouverParCourriel(ADMIN) != null) return

        // 1. Codes d'invitation : deux pour les comptes de test, les autres pour la démo
        listOf("CODE-ORG", "CODE-RANDO", "INVITE-001", "INVITE-002", "INVITE-003", "INVITE-004", "INVITE-005")
            .forEach { codes.sauvegarder(CodeInvitation(it)) }

        // 2. Administrateur
        identiteFacade.creerCompte(ADMIN, "Admin123!", Role.ADMINISTRATEUR)

        // 3. Organisateur et randonneur, créés avec le cas d'utilisation S'enregistrer
        enregistrer("CODE-ORG", ORGANISATEUR, "Org123!", "Olivia Organisatrice", "avancé")
        enregistrer("CODE-RANDO", RANDONNEUR, "Rando123!", "Raphaël Randonneur", "intermédiaire")

        // 4. L'administrateur certifie l'organisateur (niveau d'organisateur : très difficile)
        updateHiker.updateHikerAsAdmin(
            UpdateHikerAsAdminDto(
                adminEmail = ADMIN,
                hikerEmail = ORGANISATEUR,
                certification = CertificationDto("CERT-2026-001", LocalDate.of(2026, 1, 1), LocalDate.of(2028, 12, 31)),
                organizerLevel = "très difficile"
            )
        )

        // 5. Saisons d'ouverture des sentiers
        sentierFacade.modifierSaison(PeriodeSaison(Saison.HIVER, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31)))
        sentierFacade.modifierSaison(PeriodeSaison(Saison.ETE, LocalDate.of(2027, 5, 1), LocalDate.of(2027, 10, 31)))

        log.info("Données de test créées : $ADMIN, $ORGANISATEUR, $RANDONNEUR")
    }

    private fun enregistrer(code: String, courriel: String, motDePasse: String, nom: String, niveau: String) {
        registerHiker.registerHiker(
            RegisterHikerDto(
                invitationCode = code,
                email = courriel,
                password = motDePasse,
                fullName = nom,
                phone = "613-555-0100",
                address = "75 Laurier Ave E, Ottawa",
                birthDate = LocalDate.of(2000, 1, 1),
                emergencyContact = EmergencyContactDto("Contact Urgence", "613-555-0199"),
                skillLevel = niveau,
                waiverAccepted = true
            )
        )
    }

    companion object {
        const val ADMIN = "admin@cairn.ca"
        const val ORGANISATEUR = "org@cairn.ca"
        const val RANDONNEUR = "randonneur@cairn.ca"
    }
}