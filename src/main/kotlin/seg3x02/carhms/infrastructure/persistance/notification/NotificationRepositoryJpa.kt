package seg3x02.carhms.infrastructure.persistance.notification

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.notification.entities.Notification
import seg3x02.carhms.domain.notification.repositories.NotificationRepository

// Adaptateur : réalise le dépôt des notifications avec la base de données.
@Repository
class NotificationRepositoryJpa(private val jpa: NotificationJpaRepository) : NotificationRepository {

    override fun sauvegarder(notification: Notification): Notification {
        jpa.save(NotificationJpa(notification.id, notification.destinataire, notification.sujet,
            notification.contenu, notification.statut))
        return notification
    }

    override fun trouver(id: String): Notification? =
        jpa.findById(id).orElse(null)?.let { versDomaine(it) }

    override fun trouverToutes(): List<Notification> =
        jpa.findAll().map { versDomaine(it) }

    // Table -> domaine (le statut est redonné grâce au nouveau paramètre)
    private fun versDomaine(j: NotificationJpa) =
        Notification(j.id, j.destinataire, j.sujet, j.contenu, j.statut)
}