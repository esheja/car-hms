package seg3x02.carhms.infrastructure.services

import org.springframework.stereotype.Component
import seg3x02.carhms.application.services.Horloge
import java.time.LocalDateTime

// Horloge réelle : donne l'heure du système. Dans les tests, c'est HorlogeStub.
@Component
class HorlogeSysteme : Horloge {
    override fun maintenant(): LocalDateTime = LocalDateTime.now()
}