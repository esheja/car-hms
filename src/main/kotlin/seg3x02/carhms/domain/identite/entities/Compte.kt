package seg3x02.carhms.domain.identite.entities

import java.security.MessageDigest

// Compte de connexion (D6). Le mot de passe est gardé haché, jamais en clair.
class Compte(
    val id: String,
    courriel: String,
    motDePasseHache: String,
    val role: Role
) {
    var courriel = courriel; private set
    var motDePasseHache = motDePasseHache; private set

    fun changerCourriel(nouveau: String) { courriel = nouveau }

    fun changerMotDePasse(nouveau: String) { motDePasseHache = hacher(nouveau) }

    fun verifierMotDePasse(motDePasse: String): Boolean = hacher(motDePasse) == motDePasseHache

    companion object {
        // Hachage simple (SHA-256). Spring Security le remplacera au livrable 3.
        fun hacher(motDePasse: String): String =
            MessageDigest.getInstance("SHA-256").digest(motDePasse.toByteArray())
                .joinToString("") { "%02x".format(it) }
    }
}
