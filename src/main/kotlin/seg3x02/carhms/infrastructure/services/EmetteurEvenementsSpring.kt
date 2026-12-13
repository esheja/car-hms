package seg3x02.carhms.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import seg3x02.carhms.domain.commun.EmetteurEvenements
import seg3x02.carhms.domain.commun.EvenementDomaine

// Publie les événements du domaine avec le mécanisme d'événements de Spring
// et les écrit dans le journal (utile pour la démo).
@Component
class EmetteurEvenementsSpring(private val publisher: ApplicationEventPublisher) : EmetteurEvenements {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun emettre(evenement: EvenementDomaine) {
        log.info("Événement : {}", evenement)
        publisher.publishEvent(evenement)
    }
}