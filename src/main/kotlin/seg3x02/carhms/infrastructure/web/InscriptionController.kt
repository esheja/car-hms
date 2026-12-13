package seg3x02.carhms.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.CancelSignUpDto
import seg3x02.carhms.application.usecases.CancelSignUp
import java.security.Principal

// Adaptateur web des inscriptions.
@RestController
@RequestMapping("/api/inscriptions")
class InscriptionController(private val cancelSignUp: CancelSignUp) {

    // Annuler sa propre inscription (le domaine vérifie que c'est bien la sienne)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    fun annuler(@PathVariable id: String, principal: Principal) {
        cancelSignUp.cancelSignUp(CancelSignUpDto(hikerEmail = principal.name, registrationId = id))
    }
}