package seg3x02.carhms.domain.identite.services

// Hache et vérifie les mots de passe. Interface du domaine :
// l'implémentation (BCrypt) est dans l'infrastructure, un stub est utilisé dans les tests.
interface HacheurMotDePasse {
    fun hacher(motDePasse: String): String
    fun verifier(motDePasse: String, motDePasseHache: String): Boolean
}