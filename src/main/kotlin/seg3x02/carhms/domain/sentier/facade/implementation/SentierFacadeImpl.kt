package seg3x02.carhms.domain.sentier.facade.implementation

import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.PeriodeSaison
import seg3x02.carhms.domain.sentier.entities.Sentier
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import seg3x02.carhms.domain.sentier.factories.SentierFactory
import seg3x02.carhms.domain.sentier.repositories.ConfigurationSaisonsRepository
import seg3x02.carhms.domain.sentier.repositories.SentierRepository
import java.time.LocalDate

class SentierFacadeImpl(
    private val sentierRepository: SentierRepository,
    private val configurationRepository: ConfigurationSaisonsRepository,
    private val sentierFactory: SentierFactory
) : SentierFacade {

    override fun synchroniser(donnees: List<DonneesSentier>) {
        for (d in donnees) {
            // Sentier déjà connu : on le met à jour. Sinon, on le crée.
            val existant = sentierRepository.trouver(d.id)
            if (existant != null) {
                existant.mettreAJour(d)
                sentierRepository.sauvegarder(existant)
            } else {
                sentierRepository.sauvegarder(sentierFactory.creerSentier(d))
            }
        }
    }

    override fun trouverSentier(id: String): Sentier? = sentierRepository.trouver(id)

    override fun sentiersPermis(): List<Sentier> = sentierRepository.trouverTous().filter { it.randonneePermise }

    override fun verifierDisponible(sentierId: String, date: LocalDate): Sentier {
        val sentier = sentierRepository.trouver(sentierId)
            ?: throw RegleMetierException("Sentier inconnu.")
        if (!sentier.randonneePermise)
            throw RegleMetierException("La randonnée n'est pas permise sur ce sentier.")
        // La date doit être dans la saison d'ouverture du sentier (H19)
        if (!configurationRepository.obtenir().estOuvert(sentier.saison, date))
            throw RegleMetierException("La date est en dehors de la saison d'ouverture du sentier.")
        return sentier
    }

    override fun modifierSaison(periode: PeriodeSaison) {
        val config = configurationRepository.obtenir()
        config.modifierPeriode(periode)
        configurationRepository.sauvegarder(config)
    }
}
