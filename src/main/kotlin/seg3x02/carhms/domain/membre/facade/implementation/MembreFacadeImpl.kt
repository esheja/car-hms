package seg3x02.carhms.domain.membre.facade.implementation

import seg3x02.carhms.application.services.EmetteurEvenements
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.membre.entities.ModificationProfil
import seg3x02.carhms.domain.membre.entities.NouveauRandonneur
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import seg3x02.carhms.domain.membre.events.CodeInvitationUtilise
import seg3x02.carhms.domain.membre.events.RandonneurEnregistre
import seg3x02.carhms.domain.membre.events.RandonneurModifie
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.membre.factories.RandonneurFactory
import seg3x02.carhms.domain.membre.repositories.CodeInvitationRepository
import seg3x02.carhms.domain.membre.repositories.RandonneurRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period

class MembreFacadeImpl(
    private val randonneurRepository: RandonneurRepository,
    private val codeRepository: CodeInvitationRepository,
    private val randonneurFactory: RandonneurFactory,
    private val emetteur: EmetteurEvenements
) : MembreFacade {

    override fun verifierEnregistrement(infos: NouveauRandonneur, maintenant: LocalDateTime) {
        // 1. Le code doit exister et ne jamais avoir servi (H13)
        val code = codeRepository.trouver(infos.codeInvitation)
            ?: throw RegleMetierException("Le code d'invitation est invalide.")
        if (code.utilise) throw RegleMetierException("Le code d'invitation est déjà utilisé.")

        // 2. Informations obligatoires
        verifierRempli(infos.courriel, "courriel")
        verifierRempli(infos.nom, "nom")
        verifierTelephone(infos.telephone)
        verifierRempli(infos.adresse, "adresse")
        verifierRempli(infos.contactUrgence.nom, "nom du contact d'urgence")
        verifierTelephone(infos.contactUrgence.telephone)

        // 3. Courriel unique
        if (randonneurRepository.trouverParCourriel(infos.courriel) != null)
            throw RegleMetierException("Le courriel est déjà utilisé.")

        // 4. Décharge acceptée, par un tuteur si le randonneur a moins de 18 ans (H14)
        if (!infos.dechargeAcceptee) throw RegleMetierException("La décharge doit être acceptée.")
        val age = Period.between(infos.dateNaissance, maintenant.toLocalDate()).years
        if (age < 18 && infos.nomTuteur.isNullOrBlank())
            throw RegleMetierException("Le nom du tuteur légal est requis pour un randonneur mineur.")
    }

    override fun enregistrerRandonneur(infos: NouveauRandonneur, compteId: String, maintenant: LocalDateTime): String {
        verifierEnregistrement(infos, maintenant)
        // La fabrique crée le randonneur avec une adhésion active
        val randonneur = randonneurFactory.creerRandonneur(infos, compteId, maintenant.toLocalDate())
        randonneurRepository.sauvegarder(randonneur)
        // Le code ne pourra plus servir
        val code = codeRepository.trouver(infos.codeInvitation)!!
        code.utiliser(randonneur.id)
        codeRepository.sauvegarder(code)

        emetteur.emettre(RandonneurEnregistre(randonneur.id, randonneur.courriel, maintenant))
        emetteur.emettre(CodeInvitationUtilise(code.code, randonneur.id, maintenant))
        return randonneur.id
    }

    override fun trouverRandonneur(id: String): Randonneur? = randonneurRepository.trouver(id)

    override fun trouverParCourriel(courriel: String): Randonneur? = randonneurRepository.trouverParCourriel(courriel)

    // Les règles sont dans l'entité Randonneur : la façade la retrouve et lui délègue.
    override fun verifierPeutSInscrire(randonneurId: String, difficulte: Niveau) =
        obtenir(randonneurId).verifierPeutSInscrire(difficulte)

    override fun peutSInscrire(randonneurId: String, difficulte: Niveau): Boolean {
        val randonneur = obtenir(randonneurId)
        return randonneur.adhesionActive() && randonneur.niveau.peutFaire(difficulte)
    }

    override fun verifierPeutDiriger(randonneurId: String, difficulte: Niveau, date: LocalDate) =
        obtenir(randonneurId).verifierPeutDiriger(difficulte, date)

    override fun modifierProfil(randonneurId: String, modif: ModificationProfil, maintenant: LocalDateTime) {
        val randonneur = obtenir(randonneurId)
        // Les champs donnés ne peuvent pas être vides
        modif.telephone?.let { verifierTelephone(it) }
        modif.contactUrgence?.let { verifierRempli(it.nom, "nom du contact d'urgence"); verifierTelephone(it.telephone) }
        modif.adresse?.let { verifierRempli(it, "adresse") }
        // Le nouveau courriel ne doit pas appartenir à quelqu'un d'autre
        modif.courriel?.let { nouveau ->
            verifierRempli(nouveau, "courriel")
            val autre = randonneurRepository.trouverParCourriel(nouveau)
            if (autre != null && autre.id != randonneurId) throw RegleMetierException("Le courriel est déjà utilisé.")
        }
        randonneur.modifierProfil(modif)
        randonneurRepository.sauvegarder(randonneur)
        emetteur.emettre(RandonneurModifie(randonneurId, "profil", maintenant))
    }

    override fun modifierParAdministrateur(
        randonneurId: String, adhesion: StatutAdhesion?, niveau: Niveau?,
        certification: Certification?, niveauOrganisateur: Niveau?, maintenant: LocalDateTime
    ) {
        val randonneur = obtenir(randonneurId)
        adhesion?.let { randonneur.changerAdhesion(it) }        // les inscriptions déjà faites restent (H15)
        niveau?.let { randonneur.changerNiveau(it) }
        if (certification != null) {
            val niveauOrg = niveauOrganisateur
                ?: throw RegleMetierException("Le niveau d'organisateur est requis avec la certification.")
            randonneur.certifier(certification, niveauOrg)
        }
        randonneurRepository.sauvegarder(randonneur)
        emetteur.emettre(RandonneurModifie(randonneurId, "administration", maintenant))
    }

    private fun obtenir(id: String): Randonneur =
        randonneurRepository.trouver(id) ?: throw RegleMetierException("Randonneur inconnu.")

    // Un numéro valide a au moins 7 chiffres et seulement des chiffres, espaces, tirets, points, parenthèses ou +.
    private fun verifierTelephone(telephone: String) {
        verifierRempli(telephone, "téléphone")
        val chiffres = telephone.count { it.isDigit() }
        if (chiffres < 7 || telephone.any { !it.isDigit() && it !in " -.()+" })
            throw RegleMetierException("Le numéro de téléphone est invalide.")
    }

    private fun verifierRempli(valeur: String, champ: String) {
        if (valeur.isBlank()) throw RegleMetierException("Information obligatoire manquante : $champ.")
    }
}
