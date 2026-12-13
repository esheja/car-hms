package seg3x02.carhms.infrastructure.web

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.queries.CancelHikeDto
import seg3x02.carhms.application.dtos.queries.CreateHikeDto
import seg3x02.carhms.application.dtos.queries.SignUpForHikeDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.usecases.BrowseHikes
import seg3x02.carhms.application.usecases.CancelHike
import seg3x02.carhms.application.usecases.CreateHike
import seg3x02.carhms.application.usecases.SignUpForHike
import java.security.Principal
import java.time.LocalDate
import java.time.LocalDateTime

// Ce que le frontend envoie pour créer une randonnée (l'organisateur vient de la session).
data class CreationRandonneeRequete(
    val titre: String,
    val description: String = "",
    val sentierId: String,
    val debut: LocalDateTime,
    val dureeMinutes: Int,
    val dateLimite: LocalDateTime,
    val capacite: Int
)

data class AnnulationRequete(val motif: String)
data class IdReponse(val id: String)

/**
 * Adaptateur web des randonnées. Chaque méthode appelle un cas d'utilisation, rien d'autre.
 * Le courriel de l'utilisateur vient toujours de la session (principal), jamais du corps de la requête.
 */
@RestController
@RequestMapping("/api/randonnees")
class RandonneeController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val signUpForHike: SignUpForHike,
    private val cancelHike: CancelHike
) {

    // Parcourir les randonnées (public). « Pour moi » exige d'être connecté (H3).
    @GetMapping
    fun parcourir(
        @RequestParam(required = false) sentier: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulte: String?,
        @RequestParam(defaultValue = "false") pourMoi: Boolean,
        principal: Principal?
    ): List<HikeSummaryDto> =
        browseHikes.browseHikes(BrowseHikesQueryDto(sentier, date, difficulte, pourMoi, principal?.name))

    // Créer une randonnée (organisateur certifié : vérifié dans le domaine)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun creer(@RequestBody requete: CreationRandonneeRequete, principal: Principal): IdReponse {
        val id = createHike.createHike(
            CreateHikeDto(
                organizerEmail = principal.name,
                title = requete.titre,
                description = requete.description,
                trailId = requete.sentierId,
                startDateTime = requete.debut,
                expectedDurationMinutes = requete.dureeMinutes,
                registrationDeadline = requete.dateLimite,
                capacity = requete.capacite
            )
        )
        return IdReponse(id)
    }

    // S'inscrire à une randonnée
    @PostMapping("/{id}/inscriptions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    fun inscrire(@PathVariable id: String, principal: Principal) {
        signUpForHike.signUpForHike(SignUpForHikeDto(hikerEmail = principal.name, hikeId = id))
    }

    // Annuler une randonnée (organisateur de la randonnée ou administrateur, H10)
    @PostMapping("/{id}/annulation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    fun annuler(@PathVariable id: String, @RequestBody requete: AnnulationRequete, principal: Principal) {
        cancelHike.cancelHike(CancelHikeDto(hikeId = id, actorEmail = principal.name, reason = requete.motif))
    }
}