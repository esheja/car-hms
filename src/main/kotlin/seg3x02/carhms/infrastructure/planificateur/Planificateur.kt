package seg3x02.carhms.infrastructure.planificateur

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3x02.carhms.application.dtos.queries.CloseHikeDto
import seg3x02.carhms.application.dtos.queries.CompleteHikeDto
import seg3x02.carhms.application.dtos.queries.SendHikeReminderDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.usecases.CloseHike
import seg3x02.carhms.application.usecases.SendHikeReminder
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository

data class ResultatPlanificateur(val fermees: Int, val rappels: Int, val terminees: Int)

/**
 * Planificateur (H5) : chaque minute, il cherche les randonnées dont l'échéance est arrivée
 * et lance les cas d'utilisation Fermer une randonnée, Envoyer le rappel et Terminer.
 * Les règles (dates, statuts) restent vérifiées dans le domaine.
 */
@Component
class Planificateur(
    private val randonnees: RandonneeRepository,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val horloge: Horloge
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedRate = 60_000)   // chaque minute
    fun executer(): ResultatPlanificateur {
        val resultat = ResultatPlanificateur(fermer(), envoyerRappels(), terminer())
        if (resultat != ResultatPlanificateur(0, 0, 0)) log.info("Planificateur : $resultat")
        return resultat
    }

    // Ouvertes ou complètes dont la date limite est passée -> fermées (UC 6.8)
    private fun fermer(): Int {
        val maintenant = horloge.maintenant()
        val aFermer = randonnees.trouverToutes().filter {
            (it.statut == StatutRandonnee.OUVERTE || it.statut == StatutRandonnee.COMPLETE) &&
                    !maintenant.isBefore(it.dateLimite)
        }
        return aFermer.count { essayer { closeHike.closeHike(CloseHikeDto(it.id)) } }
    }

    // Fermées qui commencent dans 24 h ou moins, rappel pas encore envoyé (UC 6.9)
    private fun envoyerRappels(): Int {
        val maintenant = horloge.maintenant()
        val aRappeler = randonnees.trouverToutes().filter { it.doitRecevoirRappel(maintenant) }
        return aRappeler.count { essayer { sendHikeReminder.sendHikeReminder(SendHikeReminderDto(it.id)) } }
    }

    // Fermées dont la fin est passée -> terminées (H4)
    private fun terminer(): Int {
        val maintenant = horloge.maintenant()
        val aTerminer = randonnees.trouverToutes().filter {
            it.statut == StatutRandonnee.FERMEE && !maintenant.isBefore(it.fin())
        }
        return aTerminer.count { essayer { closeHike.completeHike(CompleteHikeDto(it.id)) } }
    }

    // Une randonnée qui échoue ne doit pas bloquer les autres
    private fun essayer(action: () -> Unit): Boolean =
        try { action(); true } catch (e: Exception) { log.warn("Planificateur : ${e.message}"); false }
}