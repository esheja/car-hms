package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.CancelSignUpDto
import seg3x02.carhms.application.dtos.queries.CloseHikeDto
import seg3x02.carhms.application.dtos.queries.CompleteHikeDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee

// Contrats : close_hike.feature et complete_hike.feature
class EtapesFermerRandonnee {

    private fun fermer(nom: String) {
        Monde.viser(nom)
        Monde.executer { Monde.closeHike.closeHike(CloseHikeDto(Monde.idRandonnee(nom))) }
    }

    private fun terminer(nom: String) {
        Monde.viser(nom)
        Monde.executer { Monde.closeHike.completeHike(CompleteHikeDto(Monde.idRandonnee(nom))) }
    }

    private fun statutDe(courriel: String) = Monde.inscriptionDe(courriel, Monde.randonneeCourante!!)?.statut

    // ---------- Préparations (fermeture) ----------

    // Date limite passée d'une heure, randonnée dans deux jours.
    @Soit("une randonnée {string} avec une date limite d'inscription arrivée")
    fun dateLimiteArrivee(nom: String) {
        val maintenant = Monde.horloge.actuel
        Monde.randonnee(nom, debut = maintenant.plusDays(2), dateLimite = maintenant.minusHours(1))
        Monde.randonneeCourante = nom
    }

    @Soit("une randonnée {string} avec une date limite dans le futur")
    fun dateLimiteFuture(nom: String) {
        Monde.randonnee(nom)
    }

    @Soit("{string} avec le statut {string} et {string} et {string} en liste d'attente")
    fun completeAvecDeuxEnAttente(nom: String, statut: String, c1: String, c2: String) {
        Monde.remplirPlaces(nom)
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.depuisTexte(statut))
        Monde.inscrire(c1, nom, StatutInscription.EN_ATTENTE)
        Monde.inscrire(c2, nom, StatutInscription.EN_ATTENTE)
        Monde.personnes = listOf(c1, c2)
    }

    @Soit("{string} avec le statut {string} et {string} confirmée")
    fun avecUneConfirmee(nom: String, statut: String, courriel: String) {
        Monde.inscrire(courriel, nom, StatutInscription.CONFIRMEE)
        Monde.remplirPlaces(nom)
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.depuisTexte(statut))
    }

    // Préparation directe : la randonnée est déjà fermée, avec une inscription confirmée de bob.
    @Soit("{string} fermée par le planificateur")
    fun dejaFermee(nom: String) {
        Monde.inscrire("bob@example.com", nom, StatutInscription.CONFIRMEE)
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.FERMEE)
        Monde.randonneeCourante = nom
    }

    @Soit("{string} en liste d'attente de {string} et le service de courriel indisponible")
    fun enAttenteCourrielIndisponible(courriel: String, nom: String) {
        Monde.inscrire(courriel, nom, StatutInscription.EN_ATTENTE)
        Monde.courriel.disponible = false
    }

    // ---------- Préparations (terminer) ----------

    @Soit("une randonnée {string} avec le statut {string} dont la date est passée")
    fun datePassee(nom: String, statut: String) {
        val debut = Monde.horloge.actuel.minusDays(2)
        Monde.randonnee(nom, StatutRandonnee.depuisTexte(statut), debut = debut)
    }

    @Soit("une randonnée {string} avec le statut {string} dont la date est dans le futur")
    fun dateFuture(nom: String, statut: String) {
        val maintenant = Monde.horloge.actuel
        Monde.randonnee(nom, StatutRandonnee.depuisTexte(statut), debut = maintenant.plusDays(2),
            dateLimite = maintenant.minusHours(1))
    }

    @Soit("une randonnée {string} terminée sur le sentier {string}")
    fun termineeSurSentier(nom: String, sentier: String) {
        Monde.ajouterSentier(sentier, seg3x02.carhms.domain.commun.Niveau.FACILE)
        Monde.randonnee(nom, StatutRandonnee.TERMINEE, debut = Monde.horloge.actuel.minusDays(3),
            sentierId = Monde.idSentier(sentier))
        Monde.inscrire("ana@example.com", nom, StatutInscription.CONFIRMEE)
        Monde.randonneeCourante = nom
    }

    // ---------- Actions ----------

    @Quand("le planificateur ferme {string}")
    fun planificateurFerme(nom: String) = fermer(nom)

    @Quand("le planificateur tente de fermer {string}")
    fun planificateurTenteDeFermer(nom: String) = fermer(nom)

    @Quand("le planificateur termine {string}")
    fun planificateurTermine(nom: String) = terminer(nom)

    @Quand("le planificateur tente de terminer {string}")
    fun planificateurTenteDeTerminer(nom: String) = terminer(nom)

    // ---------- Vérifications ----------

    @Alors("les inscriptions de {string} et {string} ont le statut {string}")
    fun inscriptionsOntLeStatut(c1: String, c2: String, statut: String) {
        assertEquals(Monde.statutInscription(statut), statutDe(c1))
        assertEquals(Monde.statutInscription(statut), statutDe(c2))
    }

    @Alors("chacun reçoit un courriel d'avertissement")
    fun chacunRecoitAvertissement() {
        for (p in Monde.personnes) assertTrue(Monde.courriel.pour(p).isNotEmpty(), "Aucun courriel pour $p")
    }

    @Alors("l'inscription d'{string} reste {string}")
    fun inscriptionReste(courriel: String, statut: String) =
        assertEquals(Monde.statutInscription(statut), statutDe(courriel))

    // Après la fermeture, bob ne peut pas annuler son inscription confirmée.
    @Alors("l'annulation d'une inscription confirmée est aussi refusée")
    fun annulationAussiRefusee() {
        val inscription = Monde.inscriptionDe("bob@example.com", Monde.randonneeCourante!!)!!
        Monde.executer { Monde.cancelSignUp.cancelSignUp(CancelSignUpDto("bob@example.com", inscription.id)) }
        assertNotNull(Monde.erreur, "L'annulation aurait dû être refusée")
        assertEquals(StatutInscription.CONFIRMEE, Monde.inscriptions.trouver(inscription.id)!!.statut)
    }

    @Alors("{string} est fermée et l'inscription de {string} est {string}")
    fun estFermeeEtInscription(nom: String, courriel: String, statut: String) {
        assertEquals(StatutRandonnee.FERMEE, Monde.randonneeNommee(nom).statut)
        assertEquals(Monde.statutInscription(statut), statutDe(courriel))
    }

    @Alors("le rapport de ce sentier compte {string} comme une randonnée tenue")
    fun rapportCompte(nom: String) {
        val r = Monde.randonneeNommee(nom)
        val jour = r.debut.toLocalDate()
        val rapport = Monde.rapportFacade.genererRapport(r.sentierId, jour.minusDays(1), jour.plusDays(1))
        assertEquals(1, rapport.nbRandonnees)
        assertEquals(1, rapport.nbParticipants)
    }
}
