package seg3x02.carhms.domain.identite.facade

import seg3x02.carhms.domain.identite.entities.Role

// Ce que le sous-domaine Identité et accès offre à la couche application.
interface IdentiteFacade {
    // Crée un compte et retourne son id. Le courriel doit être libre.
    fun creerCompte(courriel: String, motDePasse: String, role: Role): String
    fun estAdministrateur(courriel: String): Boolean
    fun verifierConnexion(courriel: String, motDePasse: String): Boolean
    fun changerCourriel(compteId: String, nouveau: String)
    fun changerMotDePasse(compteId: String, nouveau: String)
}
