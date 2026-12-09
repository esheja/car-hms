package seg3x02.carhms.domain.notification.repositories

import seg3x02.carhms.domain.notification.entities.Notification

interface NotificationRepository {
    fun sauvegarder(notification: Notification): Notification
    fun trouver(id: String): Notification?
    fun trouverToutes(): List<Notification>
}
