package seg3x02.carhms.infrastructure.securite

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import seg3x02.carhms.domain.identite.services.HacheurMotDePasse

// Réalise le hachage avec BCrypt (sel aléatoire, lent exprès contre les attaques).
@Component
class HacheurBCrypt : HacheurMotDePasse {

    private val encodeur = BCryptPasswordEncoder()

    override fun hacher(motDePasse: String): String = encodeur.encode(motDePasse)

    override fun verifier(motDePasse: String, motDePasseHache: String): Boolean =
        encodeur.matches(motDePasse, motDePasseHache)
}