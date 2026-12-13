package seg3x02.carhms.domain.identite.entities

// Compte de connexion (D6). Le mot de passe est gardé haché, jamais en clair.
// Le hachage est fait par un HacheurMotDePasse (BCrypt dans l'infrastructure), pas par le compte.
class Compte(
    val id: String,
    courriel: String,
    motDePasseHache: String,
    val role: Role
) {
    var courriel = courriel; private set
    var motDePasseHache = motDePasseHache; private set

    fun changerCourriel(nouveau: String) { courriel = nouveau }

    // Reçoit un mot de passe déjà haché.
    fun changerMotDePasse(nouveauHache: String) { motDePasseHache = nouveauHache }
}