package seg3x02.carhms.domain.randonnee.factories

import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.randonnee.entities.NouvelleRandonnee
import seg3x02.carhms.domain.randonnee.entities.Randonnee

// Crée une randonnée avec un nouvel identifiant unique.
// Interface pour l'instant : l'implémentation est un stub dans les tests (livrable 3 pour la vraie).
interface RandonneeFactory {
    fun creerRandonnee(infos: NouvelleRandonnee, difficulte: Niveau): Randonnee
}
