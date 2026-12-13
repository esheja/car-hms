package seg3x02.carhms.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import seg3x02.carhms.application.dtos.queries.CertificationDto
import seg3x02.carhms.application.dtos.queries.EmergencyContactDto
import seg3x02.carhms.application.dtos.queries.RegisterHikerDto
import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.services.ServiceCcn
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
import seg3x02.carhms.infrastructure.services.TraducteurCcn
import java.time.LocalDate

/**
 * Au démarrage :
 * - synchronise les sentiers avec la CCN (ou la copie locale si la CCN ne répond pas) ;
 * - crée les données de test la première fois (comptes, codes d'invitation, saisons).
 * Les comptes sont listés dans le README.
 */
@Component
class DonneesInitiales(
    private val comptes: CompteRepository,
    private val codes: CodeInvitationRepository,
    private val identiteFacade: IdentiteFacade,
    private val sentierFacade: SentierFacade,
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker,
    private val serviceCcn: ServiceCcn,
    private val traducteur: TraducteurCcn,
    private val objectMapper: ObjectMapper
) : CommandLineRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(vararg args: String?) {
        chargerSentiers()

        // Données de test déjà créées ? On ne recrée rien.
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

    // Copie locale des sentiers (H17) : on la met à jour avec la CCN à chaque démarrage.
    // Si la CCN ne répond pas et qu'il n'y a encore aucun sentier, on charge la réplique des données de la CCN.
    private fun chargerSentiers() {
        try {
            sentierFacade.synchroniser(serviceCcn.recupererSentiers())
            log.info("Sentiers synchronisés avec la CCN")
        } catch (e: Exception) {
            if (sentierFacade.sentiersPermis().isEmpty()) {
                val replique = objectMapper.readTree(ClassPathResource("ccn/sentiers.geojson").inputStream)
                sentierFacade.synchroniser(traducteur.traduire(replique))
                log.warn("CCN indisponible : sentiers chargés depuis la réplique locale")
            } else {
                log.warn("CCN indisponible : on garde la copie locale des sentiers")
            }
        }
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