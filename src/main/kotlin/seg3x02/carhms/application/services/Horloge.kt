package seg3x02.carhms.application.services

import java.time.LocalDateTime

// Donne la date et l'heure actuelles. Avec une interface, les tests peuvent fixer l'heure.
interface Horloge {
    fun maintenant(): LocalDateTime
}
