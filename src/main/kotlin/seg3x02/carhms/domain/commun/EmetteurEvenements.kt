package seg3x02.carhms.domain.commun

// Publie les événements de domaine. Interface du domaine : l'implémentation est dans l'infrastructure.
interface EmetteurEvenements {
    fun emettre(evenement: EvenementDomaine)
}
