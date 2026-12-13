package seg3x02.carhms.infrastructure.web

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.CertificationDto
import seg3x02.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.dtos.responses.TrailUsageReportDto
import seg3x02.carhms.application.usecases.GenerateTrailUsageReport
import seg3x02.carhms.application.usecases.UpdateHiker
import seg3x02.carhms.infrastructure.planificateur.Planificateur
import seg3x02.carhms.infrastructure.planificateur.ResultatPlanificateur
import seg3x02.carhms.infrastructure.services.HorlogeSysteme
import java.security.Principal
import java.time.LocalDate
import java.time.LocalDateTime

// Ce que l'administrateur peut changer. Un champ absent (null) veut dire « ne pas changer ».
data class ModificationAdminRequete(
    val adhesion: String? = null,               // active, expirée, suspendue
    val niveau: String? = null,                 // débutant, intermédiaire, avancé, expert
    val certification: CertificationDto? = null,
    val niveauOrganisateur: String? = null
)

data class HorlogeReponse(val maintenant: LocalDateTime, val decalageHeures: Long)

/**
 * Adaptateur web des fonctions d'administration.
 * L'accès à /api/admin/... est réservé au rôle ADMINISTRATEUR (ConfigurationSecurite),
 * et les cas d'utilisation vérifient aussi que c'est bien un administrateur.
 */
@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val updateHiker: UpdateHiker,
    private val generateTrailUsageReport: GenerateTrailUsageReport,
    private val planificateur: Planificateur,
    private val horloge: HorlogeSysteme
) {

    // Modifier un randonneur (adhésion, niveau, certification, niveau d'organisateur)
    @PutMapping("/randonneurs/{courriel}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    fun modifierRandonneur(
        @PathVariable courriel: String,
        @RequestBody requete: ModificationAdminRequete,
        principal: Principal
    ) {
        updateHiker.updateHikerAsAdmin(
            UpdateHikerAsAdminDto(
                adminEmail = principal.name,
                hikerEmail = courriel,
                membershipStatus = requete.adhesion,
                skillLevel = requete.niveau,
                certification = requete.certification,
                organizerLevel = requete.niveauOrganisateur
            )
        )
    }

    // Rapport d'utilisation d'un sentier, ex. /api/admin/rapports?sentierId=ccn-lauriault&debut=2026-01-01&fin=2026-12-31
    @GetMapping("/rapports")
    fun rapport(
        @RequestParam sentierId: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) debut: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) fin: LocalDate,
        principal: Principal
    ): TrailUsageReportDto =
        generateTrailUsageReport.generateReport(GenerateTrailUsageReportDto(principal.name, sentierId, debut, fin))

    // ---------- Démonstration du planificateur (voir le README) ----------

    // Lancer le planificateur tout de suite (Fermer une randonnée, Envoyer le rappel, Terminer)
    @PostMapping("/planificateur/executer")
    fun executerPlanificateur(): ResultatPlanificateur = planificateur.executer()

    // Heure utilisée par l'application
    @GetMapping("/horloge")
    fun horloge(): HorlogeReponse = HorlogeReponse(horloge.maintenant(), horloge.decalage.toHours())

    // Avancer l'heure de l'application, ex. /api/admin/horloge/avancer?heures=48
    @PostMapping("/horloge/avancer")
    fun avancer(@RequestParam heures: Long): HorlogeReponse {
        horloge.avancer(heures)
        return horloge()
    }

    // Revenir à l'heure réelle
    @PostMapping("/horloge/reinitialiser")
    fun reinitialiser(): HorlogeReponse {
        horloge.reinitialiser()
        return horloge()
    }
}