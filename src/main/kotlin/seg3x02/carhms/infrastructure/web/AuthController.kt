package seg3x02.carhms.infrastructure.web

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.web.bind.annotation.*

data class ConnexionRequete(val courriel: String, val motDePasse: String)
data class UtilisateurReponse(val courriel: String, val role: String)

/**
 * Connexion et utilisateur courant (cas d'utilisation Connexion).
 * La déconnexion (POST /api/auth/logout) est gérée par Spring Security (voir ConfigurationSecurite).
 * La session est gardée côté serveur ; le navigateur reçoit un cookie JSESSIONID.
 */
@RestController
@RequestMapping("/api/auth")
class AuthController(private val authenticationManager: AuthenticationManager) {

    private val depotContexte = HttpSessionSecurityContextRepository()

    @PostMapping("/login")
    fun connexion(
        @RequestBody requete: ConnexionRequete,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<UtilisateurReponse> {
        // 1. Vérifier le courriel et le mot de passe (BCrypt)
        val auth = try {
            authenticationManager.authenticate(UsernamePasswordAuthenticationToken(requete.courriel, requete.motDePasse))
        } catch (e: AuthenticationException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        }
        // 2. Garder l'utilisateur connecté dans la session
        val contexte = SecurityContextHolder.createEmptyContext()
        contexte.authentication = auth
        SecurityContextHolder.setContext(contexte)
        depotContexte.saveContext(contexte, request, response)
        return ResponseEntity.ok(reponse(auth))
    }

    // Qui est connecté ? Angular l'appelle au démarrage pour savoir quoi afficher.
    @GetMapping("/moi")
    fun moi(auth: Authentication): UtilisateurReponse = reponse(auth)

    private fun reponse(auth: Authentication): UtilisateurReponse {
        val estAdmin = auth.authorities.any { it.authority == "ROLE_ADMINISTRATEUR" }
        return UtilisateurReponse(auth.name, if (estAdmin) "ADMINISTRATEUR" else "RANDONNEUR")
    }
}