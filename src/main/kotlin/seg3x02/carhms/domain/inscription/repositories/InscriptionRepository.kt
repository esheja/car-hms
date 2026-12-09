package seg3x02.carhms.domain.inscription.repositories

import seg3x02.carhms.domain.inscription.entities.Inscription

interface InscriptionRepository {
    fun sauvegarder(inscription: Inscription): Inscription
    fun trouver(id: String): Inscription?
    fun trouverParRandonnee(randonneeId: String): List<Inscription>
    fun trouverParRandonneur(randonneurId: String): List<Inscription>
}
