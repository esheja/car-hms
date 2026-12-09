package seg3x02.carhms.contracts.etapes

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Soit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.queries.CreateHikeDto
import seg3x02.carhms.contracts.Monde
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.PeriodeSaison
import seg3x02.carhms.domain.sentier.entities.Saison
import java.time.LocalDate
import java.time.LocalDateTime

// Contrat : create_hike.feature
class EtapesCreerRandonnee {

    // Valeurs par défaut quand le contrat ne les donne pas
    private val debutDefaut = "2026-11-20 09:00"
    private val sentierDefaut = "Mont Sugar"

    // Appelle le cas d'utilisation createHike avec les valeurs données (ou par défaut).
    private fun creer(
        organisateur: String,
        sentier: String = sentierDefaut,
        debut: String = debutDefaut,
        dateLimite: String? = null,
        capacite: Int = 12,
        duree: Int = 180,
        titre: String = "Randonnée d'automne",
        sentierId: String = Monde.idSentier(sentier)
    ) {
        val debutHeure = Monde.dateHeure(debut)
        val limite = if (dateLimite != null) Monde.dateHeure(dateLimite) else debutHeure.minusDays(7)
        val dto = CreateHikeDto(organisateur, titre, "Belle sortie en groupe", sentierId,
            debutHeure, duree, limite, capacite)
        Monde.executer { Monde.idCree = Monde.createHike.createHike(dto) }
        Monde.idCree?.let { Monde.randonneeCourante = it }
    }

    // ---------- Contexte ----------

    @Soit("un organisateur {string} avec une adhésion {string}, une certification expirant le {string} et le niveau d'organisateur {string}")
    fun unOrganisateur(courriel: String, adhesion: String, expiration: String, niveau: String) {
        Monde.organisateur(courriel, Niveau.depuisTexte(niveau), Monde.jour(expiration))
        EtapesCommunes().avecUneAdhesion(courriel, adhesion)
    }

    @Soit("le sentier {string} de difficulté {string}, ouvert {string}, où la randonnée est permise")
    fun leSentierOuvert(nom: String, difficulte: String, saison: String) {
        Monde.ajouterSentier(nom, Niveau.depuisTexte(difficulte), Saison.depuisTexte(saison))
    }

    @Soit("la date et l'heure actuelles sont {string}")
    fun dateActuelle(texte: String) {
        Monde.horloge.actuel = Monde.dateHeure(texte)
    }

    // ---------- Préparations ----------

    @Soit("un sentier {string} de difficulté {string}")
    fun unSentier(nom: String, difficulte: String) {
        Monde.ajouterSentier(nom, Niveau.depuisTexte(difficulte))
    }

    @Soit("{string} avec une certification expirant le {string}")
    fun certificationExpirant(courriel: String, expiration: String) {
        val r = Monde.randonneur(courriel)
        r.certifier(Certification("CERT-2", LocalDate.of(2025, 1, 1), Monde.jour(expiration)), r.niveauOrganisateur!!)
        Monde.randonneurs.sauvegarder(r)
    }

    @Soit("un randonneur {string} sans certification")
    fun sansCertification(courriel: String) {
        Monde.randonneur(courriel)
    }

    @Soit("un sentier {string} où la randonnée n'est pas permise")
    fun sentierNonPermis(nom: String) {
        Monde.ajouterSentier(nom, Niveau.FACILE, permise = false)
    }

    @Soit("un sentier {string} de saison {string} ouvert du {string} au {string}")
    fun sentierSaisonnier(nom: String, saison: String, debut: String, fin: String) {
        val s = Saison.depuisTexte(saison)
        Monde.ajouterSentier(nom, Niveau.MODERE, s)
        Monde.sentierFacade.modifierSaison(PeriodeSaison(s, Monde.jour(debut), Monde.jour(fin)))
    }

    @Soit("la randonnée {string} créée sur {string}")
    fun randonneeCreee(nom: String, sentier: String) {
        creer("oli@cairn.ca", sentier)
        Monde.nomsRandonnees[nom] = Monde.idCree!!
    }

    @Soit("{string} dirige une randonnée le {string} de {int}h à {int}h")
    fun dirigeDeja(courriel: String, jour: String, de: Int, a: Int) {
        val debut = Monde.jour(jour).atTime(de, 0)
        Monde.randonnee("Déjà prévue", debut = debut, dureeMinutes = (a - de) * 60,
            organisateurId = Monde.idRandonneur(courriel))
    }

    @Soit("le site de la CCN indisponible")
    fun ccnIndisponible() {
        Monde.ccn.disponible = false
    }

    // ---------- Actions ----------

    @Quand("{string} crée une randonnée sur {string} le {string} avec la date limite {string} et une capacité de {int}")
    fun creeComplet(org: String, sentier: String, debut: String, limite: String, capacite: Int) =
        creer(org, sentier, debut, limite, capacite)

    @Quand("{string} crée une randonnée sur {string}")
    fun creeSurSentier(org: String, sentier: String) = creer(org, sentier)

    @Quand("{string} crée une randonnée sur {string} le {string}")
    fun creeSurSentierLe(org: String, sentier: String, debut: String) = creer(org, sentier, debut)

    @Quand("{string} crée une randonnée le {string} avec la date limite {string}")
    fun creeAvecDateLimite(org: String, debut: String, limite: String) = creer(org, debut = debut, dateLimite = limite)

    @Quand("{string} crée une randonnée sur {string} le {string} d'une durée de {int} minutes")
    fun creeAvecDuree(org: String, sentier: String, debut: String, duree: Int) = creer(org, sentier, debut, duree = duree)

    @Quand("{string} crée une randonnée avec une capacité de {int}")
    fun creeAvecCapacite(org: String, capacite: Int) = creer(org, capacite = capacite)

    @Quand("{string} crée une randonnée sans titre")
    fun creeSansTitre(org: String) = creer(org, titre = "")

    @Quand("{string} crée une randonnée sur un sentier qui n'existe pas")
    fun creeSentierInconnu(org: String) = creer(org, sentierId = "sentier-inconnu")

    @Quand("{string} crée une randonnée sur {string} avec des valeurs valides")
    fun creeValide(org: String, sentier: String) = creer(org, sentier)

    @Quand("la CCN change la difficulté de {string} à {string}")
    fun ccnChangeDifficulte(nom: String, difficulte: String) {
        val s = Monde.sentiers.trouver(Monde.idSentier(nom))!!
        Monde.sentierFacade.synchroniser(listOf(
            DonneesSentier(s.id, s.nom, Niveau.depuisTexte(difficulte), s.saison, s.randonneePermise, s.trace)
        ))
    }

    // ---------- Vérifications ----------

    @Alors("la randonnée existe avec un identifiant unique et le statut {string}")
    fun existeAvecStatut(statut: String) {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        val r = Monde.randonnees.trouver(Monde.idCree!!)
        assertNotNull(r)
        assertEquals(StatutRandonnee.depuisTexte(statut), r!!.statut)
    }

    @Alors("la difficulté {string} est copiée du sentier \\(H25)")
    fun difficulteCopiee(difficulte: String) {
        assertEquals(Niveau.depuisTexte(difficulte), Monde.randonnees.trouver(Monde.idCree!!)!!.difficulte)
    }

    @Alors("la randonnée apparaît dans « Parcourir les randonnées »")
    fun apparaitDansParcourir() {
        val liste = Monde.browseHikes.browseHikes(BrowseHikesQueryDto())
        assertTrue(liste.any { it.hikeId == Monde.idCree })
    }

    @Alors("{string} garde la difficulté {string}")
    fun gardeDifficulte(nom: String, difficulte: String) {
        assertEquals(Niveau.depuisTexte(difficulte), Monde.randonneeNommee(nom).difficulte)
    }

    @Alors("la randonnée est créée")
    fun estCreee() {
        assertNull(Monde.erreur, "Erreur inattendue : ${Monde.erreur?.message}")
        assertNotNull(Monde.idCree)
    }

    @Alors("la randonnée n'est pas créée")
    fun nEstPasCreee() {
        assertNotNull(Monde.erreur, "La randonnée aurait dû être refusée")
        assertEquals(Monde.nbRandonneesAvant, Monde.randonnees.donnees.size)
    }

    @Alors("la randonnée est {string}")
    fun laRandonneeEst(resultat: String) {
        if (resultat == "créée") estCreee() else nEstPasCreee()
    }

    @Alors("le système indique que le niveau d'organisateur est insuffisant")
    fun niveauInsuffisant() = messageContient("niveau d'organisateur")

    @Alors("le système indique que la certification expire avant la randonnée")
    fun certificationExpire() = messageContient("certification expire")

    @Alors("le système indique que la date limite dépasse deux semaines")
    fun dateLimiteDeuxSemaines() = messageContient("deux semaines")

    @Alors("le système indique le conflit d'horaire")
    fun conflitHoraire() = messageContient("horaire")

    @Alors("le système indique la règle non respectée")
    fun regleNonRespectee() {
        assertNotNull(Monde.erreur)
        assertTrue(Monde.erreur!!.message!!.isNotBlank())
    }

    @Alors("la randonnée est créée à partir de la dernière copie locale des sentiers")
    fun creeeAvecCopieLocale() = estCreee()

    @Alors("la randonnée a {int} places restantes")
    fun placesRestantes(n: Int) {
        val r = Monde.randonnees.trouver(Monde.idCree!!)!!
        assertEquals(n, Monde.inscriptionFacade.placesRestantes(r))
    }

    @Alors("{string} n'a aucune inscription à cette randonnée")
    fun aucuneInscription(courriel: String) {
        val id = Monde.idRandonneur(courriel)
        assertTrue(Monde.inscriptions.trouverParRandonnee(Monde.idCree!!).none { it.randonneurId == id })
    }

    // Vérifie que la randonnée est refusée et que le message parle de la bonne règle.
    private fun messageContient(texte: String) {
        assertNotNull(Monde.erreur, "Une erreur était attendue")
        assertTrue(Monde.erreur!!.message!!.contains(texte),
            "Le message « ${Monde.erreur!!.message} » devrait parler de « $texte »")
    }
}
