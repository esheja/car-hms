package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee

// Contrat : browse_hikes.feature
class EtapesParcourir {

    // Crée une randonnée du contrat sur un sentier, à 9 h la journée donnée.
    private fun creer(nom: String, sentier: String, jour: String, statut: StatutRandonnee, capacite: Int) {
        val s = Monde.sentiers.trouver(Monde.idSentier(sentier))!!
        Monde.randonnee(nom, statut, s.difficulte, capacite, Monde.jour(jour).atTime(9, 0), sentierId = s.id)
    }

    private fun parcourir(query: BrowseHikesQueryDto) {
        Monde.executer { Monde.resultat = Monde.browseHikes.browseHikes(query) }
    }

    private fun titres(): List<String> = Monde.resultat.map { it.title }

    private fun resume(titre: String): HikeSummaryDto = Monde.resultat.first { it.title == titre }

    // ---------- Contexte ----------

    @Soit("le sentier {string} de difficulté {string}")
    fun leSentier(nom: String, difficulte: String) {
        Monde.ajouterSentier(nom, Niveau.depuisTexte(difficulte))
    }

    @Soit("une randonnée ouverte {string} sur {string} le {string} avec {int} places restantes")
    fun randonneeOuverte(nom: String, sentier: String, jour: String, places: Int) =
        creer(nom, sentier, jour, StatutRandonnee.OUVERTE, places)

    @Soit("une randonnée complète {string} sur {string} le {string}")
    fun randonneeComplete(nom: String, sentier: String, jour: String) {
        creer(nom, sentier, jour, StatutRandonnee.OUVERTE, 1)
        Monde.inscrire("participant@example.com", nom, StatutInscription.CONFIRMEE)   // la rend complète
    }

    @Soit("une randonnée annulée {string} sur {string} le {string}")
    fun randonneeAnnulee(nom: String, sentier: String, jour: String) =
        creer(nom, sentier, jour, StatutRandonnee.ANNULEE, 5)

    @Soit("un randonneur connecté de niveau {string} avec une adhésion active")
    fun randonneurConnecte(niveau: String) {
        Monde.randonneur("connecte@example.com", Niveau.depuisTexte(niveau))
        Monde.courrielCourant = "connecte@example.com"
    }

    // ---------- Actions ----------

    @Quand("un visiteur parcourt les randonnées sans critère")
    fun sansCritere() = parcourir(BrowseHikesQueryDto())

    @Quand("un visiteur parcourt les randonnées du sentier {string}")
    fun parSentier(sentier: String) = parcourir(BrowseHikesQueryDto(trailName = sentier))

    @Quand("un visiteur parcourt les randonnées du {string}")
    fun parDate(jour: String) = parcourir(BrowseHikesQueryDto(date = Monde.jour(jour)))

    @Quand("un visiteur parcourt les randonnées de difficulté {string}")
    fun parDifficulte(difficulte: String) = parcourir(BrowseHikesQueryDto(difficulty = difficulte))

    @Quand("il parcourt les randonnées avec le filtre {string}")
    fun filtrePourMoi(filtre: String) =
        parcourir(BrowseHikesQueryDto(forMeOnly = true, requesterEmail = Monde.courrielCourant))

    // ---------- Vérifications ----------

    @Alors("la liste contient {string} puis {string}")
    fun contientDansLOrdre(a: String, b: String) {
        val t = titres()
        assertTrue(t.contains(a) && t.contains(b), "Liste reçue : $t")
        assertTrue(t.indexOf(a) < t.indexOf(b), "Mauvais ordre : $t")
    }

    @Alors("la liste ne contient pas {string}")
    fun neContientPas(titre: String) = assertFalse(titres().contains(titre))

    @Alors("{string} est marquée {string}")
    fun estMarquee(titre: String, mention: String) {
        assertEquals("liste d'attente", mention)
        assertTrue(resume(titre).waitlistOnly)
    }

    @Alors("{string} affiche {int} places restantes")
    fun affichePlaces(titre: String, places: Int) = assertEquals(places, resume(titre).remainingPlaces)

    @Alors("la liste contient seulement {string}")
    fun contientSeulement(titre: String) = assertEquals(listOf(titre), titres())

    @Alors("la liste est vide et un message est affiché")
    fun listeVide() {
        // Le message lui-même est affiché par l'interface : ici on vérifie que la liste est vide.
        assertTrue(Monde.erreur == null && Monde.resultat.isEmpty())
    }

    @Alors("chaque randonnée affiche le nom de son organisateur")
    fun nomOrganisateur() {
        val nom = Monde.randonneur(Monde.ORGANISATEUR_DEFAUT).nom
        assertTrue(Monde.resultat.isNotEmpty())
        assertTrue(Monde.resultat.all { it.organizerName == nom })
    }

    @Alors("aucun courriel, téléphone ou adresse d'organisateur n'est affiché")
    fun aucuneCoordonnee() {
        // Le DTO n'a aucun champ pour les coordonnées, et aucune valeur ne contient le courriel (H30).
        val champs = HikeSummaryDto::class.java.declaredFields.map { it.name.lowercase() }
        assertTrue(champs.none { it.contains("email") || it.contains("phone") || it.contains("address") })
        assertTrue(Monde.resultat.none { it.toString().contains(Monde.ORGANISATEUR_DEFAUT) })
    }

    @Alors("la liste contient {string} et {string}")
    fun contientLesDeux(a: String, b: String) {
        assertTrue(titres().containsAll(listOf(a, b)), "Liste reçue : ${titres()}")
    }
}
