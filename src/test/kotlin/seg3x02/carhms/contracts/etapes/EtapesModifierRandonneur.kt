package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.CertificationDto
import seg3x02.carhms.application.dtos.queries.EmergencyContactDto
import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.dtos.queries.UpdateOwnProfileDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.membre.entities.StatutAdhesion

// Contrats : update_own_profile.feature et update_hiker_as_admin.feature
class EtapesModifierRandonneur {

    private val nouveauTelephone = "613-555-0199"
    private val nouveauContact = EmergencyContactDto("Julie Roy", "613-555-0777")
    private var profilAvant: String? = null

    // « Photo » du profil pour vérifier ensuite que rien n'a changé.
    private fun photo(courriel: String): String {
        val r = Monde.randonneurs.trouverParCourriel(courriel) ?: return "aucun"
        return listOf(r.courriel, r.telephone, r.adresse, r.contactUrgence, r.niveau, r.adhesion,
            r.certification, r.niveauOrganisateur).joinToString("|")
    }

    private fun modifierSonProfil(dto: UpdateOwnProfileDto) {
        Monde.courrielCourant = dto.hikerEmail
        profilAvant = photo(dto.hikerEmail)
        Monde.executer { Monde.updateHiker.updateOwnProfile(dto) }
    }

    private fun commandeAdmin(dto: UpdateHikerAsAdminDto) {
        Monde.courrielCourant = dto.hikerEmail
        profilAvant = photo(dto.hikerEmail)
        Monde.executer { Monde.updateHiker.updateHikerAsAdmin(dto) }
    }

    // Le DTO du randonneur n'a aucun champ pour ces informations (H24, annexe A.5) :
    // on vérifie que c'est vrai, puis on envoie un DTO sans changement.
    private fun tenteSansChamp(courriel: String, champsInterdits: List<String>) {
        val champs = UpdateOwnProfileDto::class.java.declaredFields.map { it.name.lowercase() }
        val present = champs.any { c -> champsInterdits.any { c.contains(it) } }
        modifierSonProfil(UpdateOwnProfileDto(courriel))
        if (!present && Monde.erreur == null)
            Monde.erreur = RegleMetierException("Le randonneur ne peut pas modifier ce champ lui-même.")
    }

    // ---------- Préparations ----------

    @Soit("un randonneur {string} de niveau {string}")
    fun unRandonneur(courriel: String, niveau: String) {
        Monde.randonneur(courriel, Niveau.depuisTexte(niveau))
    }

    @Soit("un autre randonneur {string}")
    fun unAutreRandonneur(courriel: String) {
        Monde.randonneur(courriel)
    }

    @Soit("un administrateur {string}")
    fun unAdministrateur(courriel: String) {
        Monde.administrateur(courriel)
    }

    // ---------- Actions du randonneur ----------

    @Quand("{string} change son téléphone et son contact d'urgence")
    fun changeTelephoneEtContact(courriel: String) =
        modifierSonProfil(UpdateOwnProfileDto(courriel, phone = nouveauTelephone, emergencyContact = nouveauContact))

    @Quand("{string} change son courriel pour {string}")
    fun changeCourriel(courriel: String, nouveau: String) =
        modifierSonProfil(UpdateOwnProfileDto(courriel, newEmail = nouveau))

    @Quand("{string} change son mot de passe")
    fun changeMotDePasse(courriel: String) =
        modifierSonProfil(UpdateOwnProfileDto(courriel, newPassword = "NouveauMdp456"))

    @Quand("{string} tente de fixer son niveau à {string}")
    fun tenteDeFixerNiveau(courriel: String, niveau: String) =
        tenteSansChamp(courriel, listOf("skill", "level", "niveau"))

    @Quand("{string} tente de modifier son statut d'adhésion ou sa certification")
    fun tenteAdhesionCertification(courriel: String) =
        tenteSansChamp(courriel, listOf("membership", "certification", "adhesion"))

    @Quand("{string} change son téléphone pour une valeur invalide")
    fun telephoneInvalide(courriel: String) = modifierSonProfil(UpdateOwnProfileDto(courriel, phone = "abc"))

    @Quand("{string} tente de modifier le profil de {string}")
    fun modifierProfilAutre(demandeur: String, cible: String) {
        modifierSonProfil(UpdateOwnProfileDto(cible, phone = nouveauTelephone, requesterEmail = demandeur))
    }

    // ---------- Actions de l'administrateur ----------

    @Quand("l'administrateur fixe le niveau d'{string} à {string}")
    fun fixeNiveau(courriel: String, niveau: String) =
        commandeAdmin(UpdateHikerAsAdminDto("admin@cairn.ca", courriel, skillLevel = niveau))

    // On donne d'abord une inscription à ana pour vérifier ensuite qu'elle reste (H15).
    @Quand("l'administrateur fixe l'adhésion d'{string} à {string}")
    fun fixeAdhesion(courriel: String, adhesion: String) {
        Monde.randonnee("Sortie prévue")
        Monde.inscrire(courriel, "Sortie prévue", StatutInscription.CONFIRMEE)
        commandeAdmin(UpdateHikerAsAdminDto("admin@cairn.ca", courriel, membershipStatus = adhesion))
    }

    @Quand("l'administrateur enregistre pour {string} la certification {string} délivrée le {string} expirant le {string} avec le niveau d'organisateur {string}")
    fun enregistreCertification(courriel: String, numero: String, delivree: String, expire: String, niveau: String) =
        commandeAdmin(UpdateHikerAsAdminDto("admin@cairn.ca", courriel,
            certification = CertificationDto(numero, Monde.jour(delivree), Monde.jour(expire)), organizerLevel = niveau))

    @Quand("l'administrateur enregistre une certification délivrée le {string} expirant le {string}")
    fun certificationMauvaisesDates(delivree: String, expire: String) =
        enregistreCertification("ana@example.com", "CERT-99", delivree, expire, "difficile")

    @Quand("{string} exécute la commande d'administration sur elle-même")
    fun commandeParNonAdmin(courriel: String) =
        commandeAdmin(UpdateHikerAsAdminDto(courriel, courriel, skillLevel = "expert"))

    @Quand("l'administrateur modifie le randonneur {string}")
    fun modifieInconnu(courriel: String) =
        commandeAdmin(UpdateHikerAsAdminDto("admin@cairn.ca", courriel, skillLevel = "expert"))

    // ---------- Vérifications ----------

    @Alors("le profil d'{string} contient les nouvelles valeurs")
    fun nouvellesValeurs(courriel: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        val r = Monde.randonneurs.trouverParCourriel(courriel)!!
        assertEquals(nouveauTelephone, r.telephone)
        assertEquals(nouveauContact.name, r.contactUrgence.nom)
        assertEquals(nouveauContact.phone, r.contactUrgence.telephone)
    }

    @Alors("le randonneur est identifié par {string}")
    fun identifiePar(courriel: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertNotNull(Monde.randonneurs.trouverParCourriel(courriel))
        assertNotNull(Monde.comptes.trouverParCourriel(courriel))
        assertNull(Monde.randonneurs.trouverParCourriel(Monde.courrielCourant!!))
    }

    @Alors("elle peut se connecter avec le nouveau mot de passe seulement")
    fun nouveauMotDePasse() {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertTrue(Monde.identiteFacade.verifierConnexion(Monde.courrielCourant!!, "NouveauMdp456"))
        assertFalse(Monde.identiteFacade.verifierConnexion(Monde.courrielCourant!!, Monde.MOT_DE_PASSE))
    }

    @Alors("la modification est refusée")
    fun modificationRefusee() {
        assertNotNull(Monde.erreur, "La modification aurait dû être refusée")
        assertEquals(profilAvant, photo(Monde.courrielCourant!!))
    }

    @Alors("son niveau d'habileté reste {string}")
    fun niveauReste(niveau: String) {
        assertEquals(Niveau.depuisTexte(niveau), Monde.randonneurs.trouverParCourriel(Monde.courrielCourant!!)!!.niveau)
    }

    @Alors("rien n'est modifié")
    fun rienNEstModifie() {
        assertNotNull(Monde.erreur, "Une erreur était attendue")
        assertEquals(profilAvant, photo(Monde.courrielCourant!!))
    }

    @Alors("le système explique que le courriel est déjà utilisé")
    fun courrielDejaUtilise() = messageContient("courriel")

    @Alors("le système explique le problème de dates")
    fun problemeDeDates() = messageContient("date")

    @Alors("son adhésion est {string}")
    fun sonAdhesion(adhesion: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertEquals(StatutAdhesion.depuisTexte(adhesion), Monde.randonneurs.trouverParCourriel(Monde.courrielCourant!!)!!.adhesion)
    }

    @Alors("ses inscriptions existantes ne sont pas annulées automatiquement \\(H15)")
    fun inscriptionsGardees() {
        assertEquals(StatutInscription.CONFIRMEE, Monde.inscriptionDe(Monde.courrielCourant!!, "Sortie prévue")!!.statut)
    }

    @Alors("{string} est un organisateur de randonnée")
    fun estOrganisateur(courriel: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertTrue(Monde.randonneurs.trouverParCourriel(courriel)!!.estOrganisateur())
    }

    @Alors("son niveau d'organisateur est {string}")
    fun niveauOrganisateur(niveau: String) =
        assertEquals(Niveau.depuisTexte(niveau), Monde.randonneurs.trouverParCourriel(Monde.courrielCourant!!)!!.niveauOrganisateur)

    @Alors("la commande est refusée")
    fun commandeRefusee() = assertNotNull(Monde.erreur, "La commande aurait dû être refusée")

    private fun messageContient(texte: String) {
        assertNotNull(Monde.erreur, "Une erreur était attendue")
        assertTrue(Monde.erreur!!.message!!.contains(texte),
            "Le message « ${Monde.erreur!!.message} » devrait parler de « $texte »")
    }
}
