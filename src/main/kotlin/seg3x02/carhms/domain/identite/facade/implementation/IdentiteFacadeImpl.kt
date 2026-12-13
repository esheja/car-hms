package seg3x02.carhms.domain.identite.facade.implementation

import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.entities.Role
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.identite.factories.CompteFactory
import seg3x02.carhms.domain.identite.repositories.CompteRepository
import seg3x02.carhms.domain.identite.services.HacheurMotDePasse

class IdentiteFacadeImpl(
    private val compteRepository: CompteRepository,
    private val compteFactory: CompteFactory,
    private val hacheur: HacheurMotDePasse
) : IdentiteFacade {

    override fun creerCompte(courriel: String, motDePasse: String, role: Role): String {
        if (motDePasse.isBlank()) throw RegleMetierException("Information obligatoire manquante : mot de passe.")
        if (compteRepository.trouverParCourriel(courriel) != null)
            throw RegleMetierException("Le courriel est déjà utilisé.")
        // Le mot de passe est haché avant d'être donné à la fabrique
        val compte = compteFactory.creerCompte(courriel, hacheur.hacher(motDePasse), role)
        compteRepository.sauvegarder(compte)
        return compte.id
    }

    override fun estAdministrateur(courriel: String): Boolean =
        compteRepository.trouverParCourriel(courriel)?.role == Role.ADMINISTRATEUR

    override fun verifierConnexion(courriel: String, motDePasse: String): Boolean {
        val compte = compteRepository.trouverParCourriel(courriel) ?: return false
        return hacheur.verifier(motDePasse, compte.motDePasseHache)
    }

    override fun changerCourriel(compteId: String, nouveau: String) {
        val autre = compteRepository.trouverParCourriel(nouveau)
        if (autre != null && autre.id != compteId) throw RegleMetierException("Le courriel est déjà utilisé.")
        val compte = obtenir(compteId)
        compte.changerCourriel(nouveau)
        compteRepository.sauvegarder(compte)
    }

    override fun changerMotDePasse(compteId: String, nouveau: String) {
        if (nouveau.isBlank()) throw RegleMetierException("Le mot de passe ne peut pas être vide.")
        val compte = obtenir(compteId)
        compte.changerMotDePasse(hacheur.hacher(nouveau))
        compteRepository.sauvegarder(compte)
    }

    private fun obtenir(id: String): Compte =
        compteRepository.trouver(id) ?: throw RegleMetierException("Compte inconnu.")
}