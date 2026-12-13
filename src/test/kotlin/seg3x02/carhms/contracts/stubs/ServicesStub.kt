package seg3x02.carhms.contracts.stubs

import seg3x02.carhms.domain.commun.EmetteurEvenements
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCcn
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.services.ServiceMeteo
import seg3x02.carhms.domain.commun.EvenementDomaine
import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import java.time.LocalDate
import java.time.LocalDateTime
import seg3x02.carhms.domain.identite.services.HacheurMotDePasse

// Horloge contrôlée par les tests. Chaque appel avance d'une seconde,
// pour que deux inscriptions n'aient jamais exactement la même heure (ordre de la liste d'attente).
class HorlogeStub(var actuel: LocalDateTime) : Horloge {
    override fun maintenant(): LocalDateTime {
        val heure = actuel
        actuel = actuel.plusSeconds(1)
        return heure
    }
}

// Un courriel « envoyé » pendant un test.
data class CourrielEnvoye(val destinataire: String, val sujet: String, val contenu: String)

// Faux service de courriel : garde les courriels au lieu de les envoyer.
class CourrielStub : ServiceCourriel {
    var disponible = true
    val envoyes = mutableListOf<CourrielEnvoye>()
    override fun envoyer(destinataire: String, sujet: String, contenu: String) {
        if (!disponible) throw IllegalStateException("Service de courriel indisponible")
        envoyes.add(CourrielEnvoye(destinataire, sujet, contenu))
    }
    fun pour(destinataire: String) = envoyes.filter { it.destinataire == destinataire }
}

// Faux service météo : on choisit la prévision dans le test.
class MeteoStub : ServiceMeteo {
    var disponible = true
    var pluie = false
    var neige = false
    override fun prevision(lieu: Coordonnee, date: LocalDate): PrevisionMeteo {
        if (!disponible) throw IllegalStateException("Service météo indisponible")
        return PrevisionMeteo(date, pluie, neige)
    }
}

// Faux site de la CCN.
class CcnStub : ServiceCcn {
    var disponible = true
    val sentiers = mutableListOf<DonneesSentier>()
    override fun recupererSentiers(): List<DonneesSentier> {
        if (!disponible) throw IllegalStateException("Site de la CCN indisponible")
        return sentiers.toList()
    }
}

// Émetteur d'événements : garde la liste des événements reçus.
class EmetteurStub : EmetteurEvenements {
    val evenements = mutableListOf<EvenementDomaine>()
    override fun emettre(evenement: EvenementDomaine) { evenements.add(evenement) }
}

// Faux hacheur : simple et prévisible pour les tests (le vrai est BCrypt).
class HacheurStub : HacheurMotDePasse {
    override fun hacher(motDePasse: String) = "hache:$motDePasse"
    override fun verifier(motDePasse: String, motDePasseHache: String) = hacher(motDePasse) == motDePasseHache
}