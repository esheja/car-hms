package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.SendHikeReminderDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee

// Contrat : send_hike_reminder.feature
class EtapesRappel {

    private fun envoyerRappel(nom: String) {
        Monde.viser(nom)
        Monde.executer { Monde.sendHikeReminder.sendHikeReminder(SendHikeReminderDto(Monde.idRandonnee(nom))) }
    }

    // Courriels envoyés pendant la dernière action seulement.
    private fun nouveauxCourriels() = Monde.courriel.envoyes.drop(Monde.nbCourrielsAvant)

    // ---------- Préparations ----------

    @Soit("une randonnée {string} fermée, non annulée, qui commence dans {int} heures")
    fun fermeeQuiCommence(nom: String, heures: Int) {
        val maintenant = Monde.horloge.actuel
        Monde.randonnee(nom, StatutRandonnee.FERMEE, debut = maintenant.plusHours(heures.toLong()),
            dateLimite = maintenant.minusHours(1))
    }

    @Soit("le service météo prévoit du temps sec au point de départ")
    fun tempsSec() {
        Monde.meteo.pluie = false
        Monde.meteo.neige = false
    }

    @Soit("le service météo prévoit {string} au point de départ")
    fun prevision(prevision: String) {
        Monde.meteo.pluie = prevision == "pluie"
        Monde.meteo.neige = prevision == "neige"
    }

    @Soit("le service météo indisponible")
    fun meteoIndisponible() {
        Monde.meteo.disponible = false
    }

    @Soit("le rappel de {string} déjà envoyé")
    fun dejaEnvoye(nom: String) {
        val r = Monde.randonneeNommee(nom)
        r.marquerRappelEnvoye()
        Monde.randonnees.sauvegarder(r)
    }

    // Randonnée créée 10 h avant son début : elle commence dans quelques heures et vient d'être fermée (H31).
    @Soit("une randonnée {string} créée {int} heures avant son début, fermée à la date limite")
    fun creeeTard(nom: String, heures: Int) {
        val maintenant = Monde.horloge.actuel
        Monde.randonnee(nom, StatutRandonnee.FERMEE, debut = maintenant.plusHours(heures / 2L),
            dateLimite = maintenant.minusMinutes(1))
        Monde.inscrire("dan@example.com", nom, StatutInscription.CONFIRMEE)
    }

    // ---------- Actions ----------

    @Quand("le planificateur envoie le rappel de {string}")
    fun planificateurEnvoie(nom: String) = envoyerRappel(nom)

    // ---------- Vérifications ----------

    @Alors("{string} et {string} reçoivent un courriel avec la date, l'heure, le sentier et le point de départ")
    fun recoiventRappel(c1: String, c2: String) {
        val r = Monde.randonnees.trouver(Monde.randonneeCourante!!)!!
        val sentier = Monde.sentiers.trouver(r.sentierId)!!
        for (c in listOf(c1, c2)) {
            val courriel = nouveauxCourriels().firstOrNull { it.destinataire == c }
            assertTrue(courriel != null, "Aucun rappel pour $c")
            val contenu = courriel!!.contenu
            assertTrue(contenu.contains(r.debut.toLocalDate().toString()), "Date absente : $contenu")
            assertTrue(contenu.contains(r.debut.toLocalTime().toString()), "Heure absente : $contenu")
            assertTrue(contenu.contains(sentier.nom), "Sentier absent : $contenu")
            assertTrue(contenu.contains("départ"), "Point de départ absent : $contenu")
        }
    }

    @Alors("{string} ne reçoit rien")
    fun neRecoitRien(courriel: String) = assertTrue(nouveauxCourriels().none { it.destinataire == courriel })

    @Alors("le courriel ne contient aucun avertissement météo")
    fun aucunAvertissement() = assertTrue(nouveauxCourriels().none { it.contenu.contains("Avertissement") })

    @Alors("le courriel contient un avertissement météo")
    fun contientAvertissement() {
        assertTrue(nouveauxCourriels().isNotEmpty(), "Aucun rappel envoyé")
        assertTrue(nouveauxCourriels().all { it.contenu.contains("Avertissement") })
    }

    @Alors("le rappel de {string} est noté comme envoyé")
    fun noteCommeEnvoye(nom: String) = assertTrue(Monde.randonneeNommee(nom).rappelEnvoye)

    @Alors("le rappel est envoyé sans avertissement météo")
    fun envoyeSansAvertissement() {
        assertTrue(nouveauxCourriels().isNotEmpty(), "Aucun rappel envoyé")
        aucunAvertissement()
    }

    @Alors("aucun courriel supplémentaire n'est envoyé")
    fun aucunSupplementaire() = assertEquals(0, nouveauxCourriels().size)

    @Alors("le rappel est envoyé dès la fermeture des inscriptions")
    fun envoyeDesLaFermeture() {
        assertTrue(nouveauxCourriels().any { it.destinataire == "dan@example.com" }, "Aucun rappel envoyé")
        assertTrue(Monde.randonnees.trouver(Monde.randonneeCourante!!)!!.rappelEnvoye)
    }

    @Alors("aucun courriel n'est envoyé")
    fun aucunCourriel() = assertEquals(0, nouveauxCourriels().size)

    @Alors("le rappel est noté comme à renvoyer plus tard")
    fun aRenvoyer() = assertTrue(Monde.notificationFacade.aRenvoyer().isNotEmpty())
}
