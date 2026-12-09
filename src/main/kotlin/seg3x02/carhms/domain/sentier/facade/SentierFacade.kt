package seg3x02.carhms.domain.sentier.facade

import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.PeriodeSaison
import seg3x02.carhms.domain.sentier.entities.Sentier
import java.time.LocalDate

// Ce que le sous-domaine Sentiers offre à la couche application.
interface SentierFacade {
    // Met à jour la copie locale avec les données reçues de la CCN (H17).
    fun synchroniser(donnees: List<DonneesSentier>)
    fun trouverSentier(id: String): Sentier?
    fun sentiersPermis(): List<Sentier>
    // Retourne le sentier s'il est permis et ouvert à cette date, sinon lance une erreur.
    fun verifierDisponible(sentierId: String, date: LocalDate): Sentier
    fun modifierSaison(periode: PeriodeSaison)
}
