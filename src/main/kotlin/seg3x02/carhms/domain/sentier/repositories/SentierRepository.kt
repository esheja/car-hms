package seg3x02.carhms.domain.sentier.repositories

import seg3x02.carhms.domain.sentier.entities.Sentier

interface SentierRepository {
    fun sauvegarder(sentier: Sentier): Sentier
    fun trouver(id: String): Sentier?
    fun trouverTous(): List<Sentier>
}
