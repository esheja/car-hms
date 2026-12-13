package seg3x02.carhms.infrastructure.securite

import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import seg3x02.carhms.domain.identite.repositories.CompteRepository

// Spring Security appelle ce service à la connexion pour trouver le compte par son courriel.
// Le rôle du compte (RANDONNEUR ou ADMINISTRATEUR) devient ROLE_RANDONNEUR ou ROLE_ADMINISTRATEUR.
@Service
class ServiceUtilisateurs(private val comptes: CompteRepository) : UserDetailsService {

    override fun loadUserByUsername(courriel: String): UserDetails {
        val compte = comptes.trouverParCourriel(courriel)
            ?: throw UsernameNotFoundException("Compte inconnu : $courriel")
        return User.withUsername(compte.courriel)
            .password(compte.motDePasseHache)
            .roles(compte.role.name)
            .build()
    }
}