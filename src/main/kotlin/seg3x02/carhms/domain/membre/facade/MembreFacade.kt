package seg3x02.carhms.domain.membre.facade

import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.membre.entities.ModificationProfil
import seg3x02.carhms.domain.membre.entities.NouveauRandonneur
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import java.time.LocalDate
import java.time.LocalDateTime

// Ce que le sous-domaine Membres offre à la couche application.
interface MembreFacade {
    // Lance une erreur si l'enregistrement n'est pas valide (code, champs, décharge, tuteur).
    fun verifierEnregistrement(infos: NouveauRandonneur, maintenant: LocalDateTime)
    // Crée le randonneur avec une adhésion active et marque le code comme utilisé. Retourne l'id.
    fun enregistrerRandonneur(infos: NouveauRandonneur, compteId: String, maintenant: LocalDateTime): String
    fun trouverRandonneur(id: String): Randonneur?
    fun trouverParCourriel(courriel: String): Randonneur?
    // Lance une erreur si le randonneur ne peut pas s'inscrire à cette difficulté (adhésion, niveau + 1).
    fun verifierPeutSInscrire(randonneurId: String, difficulte: Niveau)
    // Même règle, mais retourne vrai ou faux (pour le filtre « Pour moi »).
    fun peutSInscrire(randonneurId: String, difficulte: Niveau): Boolean
    // Lance une erreur si le randonneur ne peut pas diriger une randonnée de cette difficulté à cette date.
    fun verifierPeutDiriger(randonneurId: String, difficulte: Niveau, date: LocalDate)
    fun modifierProfil(randonneurId: String, modif: ModificationProfil, maintenant: LocalDateTime)
    // Utilisée seulement par un administrateur. Un paramètre null veut dire « ne pas changer ».
    fun modifierParAdministrateur(
        randonneurId: String, adhesion: StatutAdhesion?, niveau: Niveau?,
        certification: Certification?, niveauOrganisateur: Niveau?, maintenant: LocalDateTime
    )
}
