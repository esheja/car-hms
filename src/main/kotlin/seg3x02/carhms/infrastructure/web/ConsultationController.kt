package seg3x02.carhms.infrastructure.web

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import seg3x02.carhms.application.dtos.responses.HikeDetailsDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.dtos.responses.HikerProfileDto
import seg3x02.carhms.application.dtos.responses.MyRegistrationDto
import seg3x02.carhms.application.dtos.responses.TrailDto
import seg3x02.carhms.application.usecases.ViewInformation
import java.security.Principal

// Adaptateur web des lectures pour l'interface utilisateur.
// « moi » veut toujours dire l'utilisateur connecté (courriel de la session).
@RestController
class ConsultationController(private val viewInformation: ViewInformation) {

    // Sentiers pour le formulaire « Créer une randonnée » (connecté)
    @GetMapping("/api/sentiers")
    fun sentiers(): List<TrailDto> = viewInformation.listTrails()

    // Détails d'une randonnée ouverte ou complète (public)
    @GetMapping("/api/randonnees/{id}")
    fun details(@PathVariable id: String): HikeDetailsDto = viewInformation.hikeDetails(id)

    @GetMapping("/api/moi/inscriptions")
    fun mesInscriptions(principal: Principal): List<MyRegistrationDto> =
        viewInformation.myRegistrations(principal.name)

    @GetMapping("/api/moi/randonnees")
    fun mesRandonnees(principal: Principal): List<HikeSummaryDto> =
        viewInformation.myOrganizedHikes(principal.name)

    @GetMapping("/api/moi/profil")
    fun monProfil(principal: Principal): HikerProfileDto = viewInformation.myProfile(principal.name)
}