package seg3x02.carhms.domain.membre.entities

import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import java.time.LocalDate

/**
 * Racine de l'agrégat Randonneur.
 * Contient le contact d'urgence, la décharge et la certification (objets-valeurs).
 * certification et niveauOrganisateur peuvent être donnés pour reconstruire
 * un randonneur lu dans la base (livrable 3).
 */
class Randonneur(
    val id: String,
    val compteId: String,
    courriel: String,
    val nom: String,
    telephone: String,
    adresse: String,
    val dateNaissance: LocalDate,
    contactUrgence: ContactUrgence,
    val decharge: Decharge,
    niveau: Niveau,
    val codeInvitation: String,
    adhesion: StatutAdhesion = StatutAdhesion.ACTIVE,
    certification: Certification? = null,
    niveauOrganisateur: Niveau? = null
) {
    var courriel = courriel; private set
    var telephone = telephone; private set
    var adresse = adresse; private set
    var contactUrgence = contactUrgence; private set
    var niveau = niveau; private set
    var adhesion = adhesion; private set
    var certification: Certification? = certification; private set
    var niveauOrganisateur: Niveau? = niveauOrganisateur; private set

    // Organisateur = a une certification et un niveau d'organisateur (D7).
    fun estOrganisateur(): Boolean = this.certification != null && this.niveauOrganisateur != null

    fun adhesionActive(): Boolean = adhesion == StatutAdhesion.ACTIVE

    // Règles pour s'inscrire (UC 6.5) : adhésion active et difficulté au plus niveau + 1 (H2).
    fun verifierPeutSInscrire(difficulte: Niveau) {
        if (!adhesionActive())
            throw RegleMetierException("L'adhésion doit être active pour s'inscrire.")
        if (!niveau.peutFaire(difficulte))
            throw RegleMetierException("La difficulté dépasse le niveau du randonneur plus un.")
    }

    // Règles pour diriger une randonnée (UC 6.10) : H29, H16 et H1.
    fun verifierPeutDiriger(difficulte: Niveau, date: LocalDate) {
        if (!adhesionActive())
            throw RegleMetierException("L'adhésion de l'organisateur doit être active.")
        val cert = this.certification
        val niveauOrg = this.niveauOrganisateur
        if (cert == null || niveauOrg == null)
            throw RegleMetierException("Le randonneur n'a pas de certification de chef de randonnée.")
        if (!cert.estValideLe(date))
            throw RegleMetierException("La certification expire avant la randonnée.")
        if (niveauOrg < difficulte)
            throw RegleMetierException("Le niveau d'organisateur est insuffisant pour ce sentier.")
    }

    // Changements faits par le randonneur lui-même (UC 6.7, 3a).
    fun modifierProfil(modif: ModificationProfil) {
        modif.courriel?.let { courriel = it }
        modif.telephone?.let { telephone = it }
        modif.adresse?.let { adresse = it }
        modif.contactUrgence?.let { contactUrgence = it }
    }

    // Changements faits seulement par un administrateur (UC 6.7, 3b et 3c).
    fun changerNiveau(nouveau: Niveau) { niveau = nouveau }

    fun changerAdhesion(nouvelle: StatutAdhesion) { adhesion = nouvelle }

    fun certifier(nouvelleCertification: Certification, nouveauNiveau: Niveau) {
        this.certification = nouvelleCertification
        this.niveauOrganisateur = nouveauNiveau
    }
}