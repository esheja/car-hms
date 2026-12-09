package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.SignUpForHikeDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee

// Contrat : sign_up_for_hike.feature (et une étape de close_hike.feature)
class EtapesInscription {

    // Appelle le cas d'utilisation signUpForHike.
    private fun sInscrire(courriel: String, nom: String) {
        Monde.randonneur(courriel)
        Monde.viser(nom)
        Monde.courrielCourant = courriel
        Monde.executer { Monde.signUpForHike.signUpForHike(SignUpForHikeDto(courriel, Monde.idRandonnee(nom))) }
    }

    // Rend la randonnée complète et ajoute des personnes en liste d'attente.
    private fun completeAvecAttente(nom: String, nbEnAttente: Int) {
        Monde.remplirPlaces(nom)
        Monde.modifierRandonnee(nom, statut = StatutRandonnee.COMPLETE)
        for (i in 1..nbEnAttente) Monde.inscrire("attente$i@example.com", nom, StatutInscription.EN_ATTENTE)
    }

    private fun inscriptionCourante() =
        Monde.inscriptionDe(Monde.courrielCourant!!, Monde.randonneeCourante!!)

    // ---------- Préparations ----------

    @Soit("une randonnée ouverte {string} de difficulté {string} avec {int} places restantes")
    fun ouverteAvecPlaces(nom: String, difficulte: String, places: Int) {
        Monde.randonnee(nom, difficulte = Niveau.depuisTexte(difficulte), capacite = places)
    }

    @Soit("une randonnée ouverte {string} de difficulté {string}")
    fun ouverte(nom: String, difficulte: String) {
        Monde.randonnee(nom, difficulte = Niveau.depuisTexte(difficulte))
    }

    // On ajoute d'autres participants confirmés jusqu'à ce qu'il reste n places.
    @Soit("{string} avec {int} place restante")
    fun avecPlacesRestantes(nom: String, places: Int) {
        var i = 1
        while (Monde.placesRestantes(nom) > places) Monde.inscrire("autre${i++}@example.com", nom, StatutInscription.CONFIRMEE)
    }

    @Soit("{string} avec le statut {string} et {int} personne déjà en liste d'attente")
    fun completeAvecUnePersonne(nom: String, statut: String, nb: Int) = completeAvecAttente(nom, nb)

    @Soit("{string} déjà inscrite à {string} avec le statut {string}")
    fun dejaInscrite(courriel: String, nom: String, statut: String) {
        Monde.inscrire(courriel, nom, Monde.statutInscription(statut))
    }

    @Soit("{string} a annulé son inscription à {string} complète avec {int} personnes en attente")
    fun aAnnule(courriel: String, nom: String, nb: Int) {
        val ancienne = Monde.inscrire(courriel, nom, StatutInscription.EN_ATTENTE)
        ancienne.annuler(Monde.horloge.maintenant())
        Monde.inscriptions.sauvegarder(ancienne)
        completeAvecAttente(nom, nb)
    }

    @Soit("{string} inscrite à une randonnée de {int}h à {int}h le {string}")
    fun inscriteAilleurs(courriel: String, de: Int, a: Int, jour: String) {
        Monde.randonnee("Autre randonnée", debut = Monde.jour(jour).atTime(de, 0), dureeMinutes = (a - de) * 60)
        Monde.inscrire(courriel, "Autre randonnée", StatutInscription.CONFIRMEE)
    }

    @Soit("{string} a lieu de {int}h à {int}h le {string}")
    fun aLieu(nom: String, de: Int, a: Int, jour: String) {
        val debut = Monde.jour(jour).atTime(de, 0)
        Monde.modifierRandonnee(nom, debut = debut, dureeMinutes = (a - de) * 60, dateLimite = debut.minusDays(1))
    }

    @Soit("{string} l'organisateur de {string}")
    fun estOrganisateur(courriel: String, nom: String) {
        Monde.modifierRandonnee(nom, organisateurId = Monde.idRandonneur(courriel))
    }

    // ---------- Actions ----------

    @Quand("{string} s'inscrit à {string}")
    fun sInscritA(courriel: String, nom: String) = sInscrire(courriel, nom)

    @Quand("{string} s'inscrit de nouveau à {string}")
    fun sInscritDeNouveau(courriel: String, nom: String) = sInscrire(courriel, nom)

    @Quand("{string} tente de s'inscrire à {string}")
    fun tenteDeSInscrire(courriel: String, nom: String) = sInscrire(courriel, nom)

    // ---------- Vérifications ----------

    @Alors("son inscription a le statut {string} avec l'heure de l'inscription")
    fun statutAvecHeure(statut: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        val i = inscriptionCourante()
        assertNotNull(i)
        assertEquals(Monde.statutInscription(statut), i!!.statut)
        assertNotNull(i.dateInscription)
    }

    @Alors("son inscription a le statut {string}")
    fun sonStatut(statut: String) {
        assertEquals(Monde.statutInscription(statut), inscriptionCourante()?.statut)
    }

    @Alors("son inscription a le statut {string} en position {int}")
    fun statutEnPosition(statut: String, position: Int) {
        sonStatut(statut)
        assertEquals(position, Monde.positionDe(Monde.courrielCourant!!, Monde.randonneeCourante!!))
    }

    @Alors("son inscription est {string} en position {int}")
    fun estEnPosition(statut: String, position: Int) = statutEnPosition(statut, position)

    @Alors("{string} a {int} place restante")
    fun aPlaceRestante(nom: String, places: Int) = assertEquals(places, Monde.placesRestantes(nom))

    @Alors("un courriel de confirmation est envoyé à {string}")
    fun courrielConfirmation(courriel: String) {
        assertTrue(Monde.courriel.pour(courriel).isNotEmpty(), "Aucun courriel envoyé à $courriel")
    }

    @Alors("le courriel envoyé indique la position {int}")
    fun courrielPosition(position: Int) {
        val dernier = Monde.courriel.pour(Monde.courrielCourant!!).lastOrNull()
        assertNotNull(dernier, "Aucun courriel envoyé")
        assertTrue(dernier!!.contenu.contains("position $position"), "Contenu : ${dernier.contenu}")
    }

    @Alors("le système explique que la difficulté dépasse le niveau du randonneur plus un")
    fun expliqueDifficulte() = messageContient("niveau du randonneur plus un")

    @Alors("le système explique que l'adhésion doit être active")
    fun expliqueAdhesion() = messageContient("adhésion")

    @Alors("le système explique le conflit d'horaire")
    fun expliqueConflit() = messageContient("horaire")

    @Alors("il reste une seule inscription active")
    fun uneSeuleActive() {
        val id = Monde.idRandonneur(Monde.courrielCourant!!)
        val actives = Monde.inscriptions.trouverParRandonnee(Monde.randonneeCourante!!)
            .count { it.randonneurId == id && it.estActive() }
        assertEquals(1, actives)
    }

    @Alors("aucune inscription n'est créée pour {string} à {string}")
    fun aucuneInscriptionCreee(courriel: String, nom: String) {
        assertNotNull(Monde.erreur)
        assertNull(Monde.inscriptionDe(courriel, nom))
    }

    private fun messageContient(texte: String) {
        assertNotNull(Monde.erreur, "Une erreur était attendue")
        assertTrue(Monde.erreur!!.message!!.contains(texte),
            "Le message « ${Monde.erreur!!.message} » devrait parler de « $texte »")
    }
}
