package seg3x02.carhms.domain.sentier.factories

import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.Sentier

// Crée un sentier à partir des données de la CCN. Stub dans les tests pour l'instant.
interface SentierFactory {
    fun creerSentier(donnees: DonneesSentier): Sentier
}
