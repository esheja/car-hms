package seg3x02.carhms.infrastructure.services

import org.springframework.stereotype.Component
import seg3x02.carhms.application.services.Horloge
import java.time.Duration
import java.time.LocalDateTime

// Horloge réelle (heure du système) avec un décalage pour la démonstration :
// l'administrateur peut avancer l'heure pour déclencher la fermeture, le rappel
// et la fin d'une randonnée sans attendre la vraie échéance. Le décalage revient à 0 au redémarrage.
@Component
class HorlogeSysteme : Horloge {

    @Volatile
    private var ecart: Duration = Duration.ZERO

    // Lecture seulement de l'extérieur
    val decalage: Duration get() = ecart

    override fun maintenant(): LocalDateTime = LocalDateTime.now().plus(ecart)

    fun avancer(heures: Long) { ecart = ecart.plusHours(heures) }

    fun reinitialiser() { ecart = Duration.ZERO }
}