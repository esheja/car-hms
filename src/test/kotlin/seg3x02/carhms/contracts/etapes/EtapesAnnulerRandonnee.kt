package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.CancelHikeDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import java.time.LocalDate

// Contrat : cancel_hike.feature (et une étape de send_hike_reminder.feature)
class EtapesAnnulerRandonnee {

    private fun annuler(acteur: String, nom: String, motif: String) {
        Monde.viser(nom)
        Monde.motif = motif
        Monde.executer { Monde.cancelHike.cancelHike(CancelHikeDto(Monde.idRandonnee(nom), acteur, motif)) }
    }

    private fun statutDe(courriel: String) = Monde.inscriptionDe(courriel, Monde.randonneeCourante!!)?.statut

    // ---------- Préparations ----------

    @Soit("un organisateur {string} et un administrateur {string}")
    fun organisateurEtAdmin(organisateur: String, admin: String) {
        Monde.organisateur(organisateur, Niveau.DIFFICILE, LocalDate.of(2028, 1, 1))
        Monde.administrateur(admin)
    }

    @Soit("une randonnée {string} créée par {string}, qui n'a pas commencé")
    fun creeePar(nom: String, organisateur: String) {
        Monde.randonnee(nom, organisateurId = Monde.idRandonneur(organisateur))
    }

    // Utilisée aussi par send_hike_reminder.feature
    @Soit("{string} avec une inscription {string} à {string}")
    fun avecUneInscription(courriel: String, statut: String, nom: String) {
        Monde.inscrire(courriel, nom, Monde.statutInscription(statut))
    }

    @Soit("un autre organisateur {string}")
    fun autreOrganisateur(courriel: String) {
        Monde.organisateur(courriel, Niveau.DIFFICILE, LocalDate.of(2028, 1, 1))
    }

    // La randonnée a commencé il y a une heure.
    @Soit("{string} qui a déjà commencé")
    fun dejaCommencee(nom: String) {
        val debut = Monde.horloge.actuel.minusHours(1)
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.FERMEE, debut = debut, dateLimite = debut.minusDays(1))
    }

    // ---------- Actions ----------

    @Quand("{string} annule {string} avec le motif {string}")
    fun annuleAvecMotif(acteur: String, nom: String, motif: String) = annuler(acteur, nom, motif)

    @Quand("{string} annule {string} avec un motif vide")
    fun annuleMotifVide(acteur: String, nom: String) = annuler(acteur, nom, "")

    // ---------- Vérifications ----------

    @Alors("l'auteur {string} et le motif {string} sont enregistrés")
    fun auteurEtMotif(auteur: String, motif: String) {
        val dernier = Monde.randonnees.trouver(Monde.randonneeCourante!!)!!.historique.last()
        assertEquals(auteur, dernier.auteur)
        assertEquals(motif, dernier.motif)
    }

    @Alors("l'auteur {string} est enregistré")
    fun auteurEnregistre(auteur: String) =
        assertEquals(auteur, Monde.randonnees.trouver(Monde.randonneeCourante!!)!!.historique.last().auteur)

    @Alors("les inscriptions d'{string} et de {string} sont {string}")
    fun inscriptionsSont(c1: String, c2: String, statut: String) {
        assertEquals(Monde.statutInscription(statut), statutDe(c1))
        assertEquals(Monde.statutInscription(statut), statutDe(c2))
        Monde.personnes = listOf(c1, c2)
    }

    @Alors("chacune reçoit un courriel contenant le motif")
    fun courrielAvecMotif() {
        for (p in Monde.personnes)
            assertTrue(Monde.courriel.pour(p).any { it.contenu.contains(Monde.motif!!) }, "Pas de courriel avec le motif pour $p")
    }

    @Alors("{string} et toutes ses inscriptions sont {string}")
    fun toutAnnule(nom: String, statut: String) {
        assertEquals(StatutRandonnee.ANNULEE, Monde.randonneeNommee(nom).statut)
        val inscriptions = Monde.inscriptions.trouverParRandonnee(Monde.idRandonnee(nom))
        assertTrue(inscriptions.all { it.statut == StatutInscription.ANNULEE })
    }

    @Alors("l'envoi des courriels est réessayé plus tard")
    fun courrielsReessayes() {
        assertTrue(Monde.notificationFacade.aRenvoyer().size >= 2, "Les courriels devraient attendre d'être renvoyés")
    }
}
