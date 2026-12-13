package seg3x02.carhms.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import seg3x02.carhms.domain.commun.RegleMetierException

data class ErreurReponse(val message: String)

// Transforme les erreurs en réponses JSON que le frontend peut afficher.
@RestControllerAdvice
class GestionErreurs {

    // Une règle du club n'est pas respectée : 400 avec le message du domaine (en français)
    @ExceptionHandler(RegleMetierException::class)
    fun regleMetier(e: RegleMetierException): ResponseEntity<ErreurReponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErreurReponse(e.message ?: "Règle non respectée."))

    // Requête mal formée (ex. date invalide, champ manquant)
    @ExceptionHandler(IllegalArgumentException::class, NoSuchElementException::class)
    fun requeteInvalide(e: RuntimeException): ResponseEntity<ErreurReponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErreurReponse(e.message ?: "Requête invalide."))
}