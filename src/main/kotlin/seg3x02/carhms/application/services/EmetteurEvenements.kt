package seg3x02.carhms.application.services

import seg3x02.carhms.domain.commun.EvenementDomaine

// Publie les événements de domaine. L'implémentation est un stub dans les tests pour l'instant.
interface EmetteurEvenements {
    fun emettre(evenement: EvenementDomaine)
}
