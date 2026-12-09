package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.CancelSignUpDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.inscription.entities.StatutInscription

// Contrat : cancel_sign_up.feature
class EtapesAnnulerInscription {

    // Appelle le cas d'utilisation cancelSignUp.
    private fun annuler(demandeur: String, inscriptionId: String, nom: String) {
        Monde.randonneur(demandeur)
        Monde.viser(nom)
        Monde.inscriptionCourante = inscriptionId
        Monde.executer { Monde.cancelSignUp.cancelSignUp(CancelSignUpDto(demandeur, inscriptionId)) }
    }

    private fun statutDe(courriel: String): StatutInscription? =
        Monde.inscriptionDe(courriel, Monde.randonneeCourante!!)?.statut

    // ---------- Préparations ----------

    @Soit("une randonnée {string} de capacité {int} avec la date limite d'inscription dans le futur")
    fun randonneeCapacite(nom: String, capacite: Int) {
        Monde.randonnee(nom, capacite = capacite)
    }

    @Soit("{string} première en liste d'attente de {string}")
    fun premiereEnAttente(courriel: String, nom: String) {
        Monde.inscrire(courriel, nom, StatutInscription.EN_ATTENTE)
    }

    @Soit("{string} et {string} en liste d'attente de {string} dans cet ordre")
    fun deuxEnAttente(premier: String, deuxieme: String, nom: String) {
        Monde.inscrire(premier, nom, StatutInscription.EN_ATTENTE)
        Monde.inscrire(deuxieme, nom, StatutInscription.EN_ATTENTE)
    }

    @Soit("la date limite d'inscription de {string} passée")
    fun dateLimitePassee(nom: String) {
        Monde.modifierRandonnee(nom, dateLimite = Monde.horloge.actuel.minusHours(1))
    }

    // Dernière inscription de ce randonneur, déjà annulée avant l'action.
    @Soit("l'inscription d'{string} déjà {string}")
    fun dejaAnnulee(courriel: String, statut: String) {
        val idR = Monde.idRandonneur(courriel)
        val i = Monde.inscriptions.donnees.values.filter { it.randonneurId == idR }.maxBy { it.dateInscription }
        i.annuler(Monde.horloge.maintenant())
        Monde.inscriptions.sauvegarder(i)
        Monde.inscriptionCourante = i.id
    }

    // ---------- Actions ----------

    @Quand("{string} annule son inscription à {string}")
    fun annuleSonInscription(courriel: String, nom: String) {
        Monde.courrielCourant = courriel
        val i = Monde.inscriptionDe(courriel, nom)!!
        annuler(courriel, i.id, nom)
    }

    @Quand("{string} annule l'inscription d'{string} à {string}")
    fun annuleLInscriptionDUnAutre(demandeur: String, proprietaire: String, nom: String) {
        Monde.courrielCourant = proprietaire
        annuler(demandeur, Monde.inscriptionDe(proprietaire, nom)!!.id, nom)
    }

    @Quand("{string} annule de nouveau cette inscription")
    fun annuleDeNouveau(courriel: String) {
        val inscription = Monde.inscriptions.trouver(Monde.inscriptionCourante!!)!!
        annuler(courriel, inscription.id, inscription.randonneeId)
    }

    // ---------- Vérifications ----------

    @Alors("l'inscription d'{string} a le statut {string}")
    fun statutDApostrophe(courriel: String, statut: String) =
        assertEquals(Monde.statutInscription(statut), statutDe(courriel))

    @Alors("l'inscription de {string} a le statut {string}")
    fun statutDeLInscription(courriel: String, statut: String) =
        assertEquals(Monde.statutInscription(statut), statutDe(courriel))

    @Alors("{string} reçoit un courriel")
    fun recoitUnCourriel(courriel: String) {
        assertTrue(Monde.courriel.pour(courriel).isNotEmpty(), "Aucun courriel pour $courriel")
    }

    @Alors("{string} devient première en liste d'attente")
    fun devientPremiere(courriel: String) =
        assertEquals(1, Monde.positionDe(courriel, Monde.randonneeCourante!!))

    @Alors("{string} avance en première position")
    fun avanceEnPremiere(courriel: String) = devientPremiere(courriel)

    @Alors("{string} et {string} restent {string}")
    fun restent(c1: String, c2: String, statut: String) {
        assertEquals(Monde.statutInscription(statut), statutDe(c1))
        assertEquals(Monde.statutInscription(statut), statutDe(c2))
    }

    @Alors("l'inscription reste {string}")
    fun inscriptionReste(statut: String) =
        assertEquals(Monde.statutInscription(statut), statutDe(Monde.courrielCourant!!))
}
