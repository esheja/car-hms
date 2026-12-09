package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.EmergencyContactDto
import seg3x02.carhms.application.dtos.queries.RegisterHikerDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.membre.entities.CodeInvitation
import seg3x02.carhms.domain.membre.entities.StatutAdhesion

// Contrat : register_hiker.feature
class EtapesEnregistrerRandonneur {

    // Appelle registerHiker. Les valeurs non données dans le contrat sont valides par défaut.
    private fun enregistrer(
        code: String,
        courriel: String = "ana@example.com",
        naissance: String = "1990-05-01",
        niveau: String = "intermédiaire",
        decharge: Boolean = true,
        tuteur: String? = null,
        telephone: String = "613-555-0123"
    ) {
        Monde.courrielCourant = courriel
        val dto = RegisterHikerDto(code, courriel, Monde.MOT_DE_PASSE, "Ana Tremblay", telephone,
            "12 rue Rideau, Ottawa", Monde.jour(naissance), EmergencyContactDto("Marc Tremblay", "613-555-0456"),
            niveau, decharge, tuteur)
        Monde.executer { Monde.registerHiker.registerHiker(dto) }
    }

    private fun randonneurCourant() = Monde.randonneurs.trouverParCourriel(Monde.courrielCourant!!)

    // ---------- Préparations ----------

    @Soit("le code d'invitation {string} valide et jamais utilisé")
    fun codeValide(code: String) {
        Monde.codes.sauvegarder(CodeInvitation(code))
    }

    @Soit("aucun compte avec le courriel {string}")
    fun aucunCompte(courriel: String) {
        assertNull(Monde.randonneurs.trouverParCourriel(courriel))
        assertNull(Monde.comptes.trouverParCourriel(courriel))
    }

    @Soit("le code {string} déjà utilisé par un autre randonneur")
    fun codeDejaUtilise(code: String) {
        Monde.codes.trouver(code)!!.utiliser("autre-randonneur")
    }

    @Soit("un randonneur existant avec le courriel {string}")
    fun randonneurExistant(courriel: String) {
        Monde.randonneur(courriel)
    }

    // ---------- Actions ----------

    @Quand("le visiteur s'enregistre avec le code {string}, le courriel {string}, né le {string}, au niveau {string}, et accepte la décharge")
    fun enregistrementComplet(code: String, courriel: String, naissance: String, niveau: String) =
        enregistrer(code, courriel, naissance, niveau)

    @Quand("le visiteur né le {string} s'enregistre avec le code {string} et la décharge acceptée par le tuteur {string}")
    fun mineurAvecTuteur(naissance: String, code: String, tuteur: String) =
        enregistrer(code, naissance = naissance, tuteur = tuteur)

    @Quand("le visiteur né le {string} s'enregistre avec le code {string} sans nom de tuteur")
    fun mineurSansTuteur(naissance: String, code: String) = enregistrer(code, naissance = naissance)

    @Quand("le visiteur s'enregistre avec le code {string}")
    fun avecCode(code: String) = enregistrer(code)

    @Quand("le visiteur s'enregistre avec le code {string} et le courriel {string}")
    fun avecCodeEtCourriel(code: String, courriel: String) {
        // Le randonneur existe déjà : on retient combien il y en a pour vérifier qu'aucun n'est ajouté.
        enregistrer(code, courriel)
    }

    @Quand("le visiteur s'enregistre avec le code {string} mais refuse la décharge")
    fun refuseDecharge(code: String) = enregistrer(code, decharge = false)

    @Quand("le visiteur s'enregistre avec le code {string} sans numéro de téléphone")
    fun sansTelephone(code: String) = enregistrer(code, telephone = "")

    // ---------- Vérifications ----------

    @Alors("le randonneur {string} existe avec une adhésion {string}")
    fun existeAvecAdhesion(courriel: String, adhesion: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertEquals(StatutAdhesion.depuisTexte(adhesion), Monde.randonneurs.trouverParCourriel(courriel)?.adhesion)
    }

    @Alors("le randonneur existe avec une adhésion {string}")
    fun leRandonneurExiste(adhesion: String) = existeAvecAdhesion(Monde.courrielCourant!!, adhesion)

    // Utilisée aussi par update_hiker_as_admin.feature
    @Alors("son niveau d'habileté est {string}")
    fun sonNiveauEst(niveau: String) {
        assertEquals(Niveau.depuisTexte(niveau), randonneurCourant()?.niveau)
    }

    @Alors("le code {string} est marqué comme utilisé")
    fun codeUtilise(code: String) = assertTrue(Monde.codes.trouver(code)!!.utilise)

    @Alors("le code {string} reste non utilisé")
    fun codeNonUtilise(code: String) = assertFalse(Monde.codes.trouver(code)!!.utilise)

    @Alors("le randonneur peut se connecter")
    fun peutSeConnecter() =
        assertTrue(Monde.identiteFacade.verifierConnexion(Monde.courrielCourant!!, Monde.MOT_DE_PASSE))

    @Alors("le nom du tuteur {string} et la date d'acceptation sont enregistrés")
    fun tuteurEnregistre(tuteur: String) {
        val decharge = randonneurCourant()!!.decharge
        assertEquals(tuteur, decharge.nomTuteur)
        assertNotNull(decharge.dateAcceptation)
    }

    // Aucun nouveau randonneur ni compte pour ce courriel (sauf celui qui existait déjà).
    @Alors("aucun compte n'est créé")
    fun aucunCompteCree() {
        assertNotNull(Monde.erreur, "L'enregistrement aurait dû être refusé")
        val avecCeCourriel = Monde.randonneurs.donnees.values.count { it.courriel == Monde.courrielCourant }
        assertTrue(avecCeCourriel <= 1)
        assertTrue(Monde.randonneurs.donnees.values.none { it.nom == "Ana Tremblay" })
    }

    @Alors("le système indique que le nom du tuteur légal est requis")
    fun tuteurRequis() = messageContient("tuteur")

    @Alors("le système indique que le code est invalide")
    fun codeInvalide() = messageContient("invalide")

    @Alors("le système indique que le code est déjà utilisé")
    fun codeDejaUtiliseMessage() = messageContient("déjà utilisé")

    @Alors("le système indique l'information manquante")
    fun informationManquante() = messageContient("téléphone")

    private fun messageContient(texte: String) {
        assertNotNull(Monde.erreur, "Une erreur était attendue")
        assertTrue(Monde.erreur!!.message!!.contains(texte),
            "Le message « ${Monde.erreur!!.message} » devrait parler de « $texte »")
    }
}
