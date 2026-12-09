package seg3x02.carhms.application.services

import seg3x02.carhms.domain.sentier.entities.DonneesSentier

// Données ouvertes des sentiers de la CCN, déjà traduites dans notre vocabulaire.
// Lance une exception si le site de la CCN ne répond pas (H17).
interface ServiceCcn {
    fun recupererSentiers(): List<DonneesSentier>
}
