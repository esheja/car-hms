package seg3x02.carhms.infrastructure.securite

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler

/**
 * Règles d'accès (attribut de qualité : authentification et autorisation).
 * - Sans connexion : seulement consulter les randonnées, s'enregistrer et se connecter.
 * - /api/admin/... : administrateurs seulement.
 * - Tout le reste : il faut être connecté. Les règles plus fines (ex. organisateur)
 *   sont vérifiées dans le domaine.
 */
@Configuration
@EnableWebSecurity
class ConfigurationSecurite {

    // Même algorithme que HacheurBCrypt, utilisé par Spring pour vérifier le mot de passe à la connexion.
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    // Permet au contrôleur de connexion de vérifier le courriel et le mot de passe.
    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager =
        config.authenticationManager

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            // Le frontend et le backend sont servis à la même adresse (voir Docker), voir les hypothèses.
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/error").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/randonneurs").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/randonnees", "/api/randonnees/*").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMINISTRATEUR")
                    .anyRequest().authenticated()
            }
            // Pas connecté : on répond 401 (pas de page de connexion HTML, c'est Angular qui l'affiche)
            .exceptionHandling { it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) }
            .logout {
                it.logoutUrl("/api/auth/logout")
                    .logoutSuccessHandler(HttpStatusReturningLogoutSuccessHandler())
            }
        return http.build()
    }
}