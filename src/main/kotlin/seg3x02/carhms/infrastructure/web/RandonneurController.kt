package seg3x02.carhms.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.EmergencyContactDto
import seg3x02.carhms.application.dtos.queries.RegisterHikerDto
import seg3x02.carhms.application.dtos.queries.UpdateOwnProfileDto
import seg3x02.carhms.application.usecases.RegisterHiker
import seg3x02.carhms.application.usecases.UpdateHiker
import java.security.Principal

// Ce que le randonneur peut changer lui-même. Pas de niveau ici (H24).
data class ModificationProfilRequete(
    val nouveauCourriel: String? = null,
    val nouveauMotDePasse: String? = null,
    val telephone: String? = null,
    val adresse: String? = null,
    val contactUrgence: EmergencyContactDto? = null
)

// Adaptateur web des randonneurs.
@RestController
class RandonneurController(
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker
) {

    // S'enregistrer avec un code d'invitation (public)
    @PostMapping("/api/randonneurs")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun enregistrer(@RequestBody requete: RegisterHikerDto) {
        registerHiker.registerHiker(requete)
    }

    // Modifier son propre profil. Le randonneur visé est toujours celui qui est connecté.
    @PutMapping("/api/moi/profil")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    fun modifierProfil(@RequestBody requete: ModificationProfilRequete, principal: Principal) {
        updateHiker.updateOwnProfile(
            UpdateOwnProfileDto(
                hikerEmail = principal.name,
                newEmail = requete.nouveauCourriel,
                newPassword = requete.nouveauMotDePasse,
                phone = requete.telephone,
                address = requete.adresse,
                emergencyContact = requete.contactUrgence
            )
        )
    }
}