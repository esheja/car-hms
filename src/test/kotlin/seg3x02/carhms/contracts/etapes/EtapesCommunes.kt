package seg3x02.carhms.contracts.etapes

import io.cucumber.java.Before
import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee

// Étapes utilisées par plusieurs contrats. Chaque phrase ne doit être définie qu'une seule fois.
class EtapesCommunes {

    // Avant chaque scénario, on repart de zéro.
    @Before
    fun avantChaqueScenario() = Monde.reinitialiser()

    @Soit("un randonneur {string} de niveau {string} avec une adhésion {string}")
    fun unRandonneurAvecAdhesion(courriel: String, niveau: String, adhesion: String) {
        Monde.randonneur(courriel, Niveau.depuisTexte(niveau), StatutAdhesion.depuisTexte(adhesion))
        Monde.courrielCourant = courriel
    }

    // Change l'adhésion d'un randonneur ou d'un organisateur déjà créé.
    @Soit("{string} avec une adhésion {string}")
    fun avecUneAdhesion(courriel: String, adhesion: String) {
        val r = Monde.randonneur(courriel)
        r.changerAdhesion(StatutAdhesion.depuisTexte(adhesion))
        Monde.randonneurs.sauvegarder(r)
    }

    @Soit("{string} avec le statut {string}")
    fun avecLeStatut(nom: String, statut: String) {
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.depuisTexte(statut))
    }

    @Soit("{string} et {string} avec des inscriptions {string} à {string}")
    fun deuxInscriptions(courriel1: String, courriel2: String, statut: String, nom: String) {
        Monde.inscrire(courriel1, nom, Monde.statutInscription(statut))
        Monde.inscrire(courriel2, nom, Monde.statutInscription(statut))
    }

    @Soit("le service de courriel indisponible")
    fun courrielIndisponible() {
        Monde.courriel.disponible = false
    }

    @Alors("{string} a le statut {string}")
    fun aLeStatut(nom: String, statut: String) {
        assertEquals(StatutRandonnee.depuisTexte(statut), Monde.randonneeNommee(nom).statut)
    }

    @Alors("{string} garde son statut")
    fun gardeSonStatut(nom: String) {
        assertEquals(Monde.statutAvant, Monde.randonneeNommee(nom).statut)
    }

    @Alors("{string} garde le statut {string}")
    fun gardeLeStatut(nom: String, statut: String) {
        assertEquals(StatutRandonnee.depuisTexte(statut), Monde.randonneeNommee(nom).statut)
    }

    @Alors("le changement de statut est enregistré avec {string} comme auteur")
    fun changementAvecAuteur(auteur: String) {
        val randonnee = Monde.randonnees.trouver(Monde.randonneeCourante!!)!!
        assertEquals(auteur, randonnee.historique.last().auteur)
    }

    @Alors("l'inscription est refusée")
    fun inscriptionRefusee() {
        assertNotNull(Monde.erreur, "L'inscription aurait dû être refusée")
    }

    @Alors("l'annulation est refusée")
    fun annulationRefusee() {
        assertNotNull(Monde.erreur, "L'annulation aurait dû être refusée")
    }

    // Le courriel n'est pas parti : une notification attend d'être renvoyée (H20).
    @Alors("l'envoi du courriel est réessayé plus tard")
    fun courrielReessaye() {
        assertTrue(Monde.notificationFacade.aRenvoyer().isNotEmpty(), "Aucun courriel à renvoyer")
    }
}
