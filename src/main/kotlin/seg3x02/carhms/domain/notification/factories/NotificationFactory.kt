package seg3x02.carhms.domain.notification.factories

import seg3x02.carhms.domain.notification.entities.Notification

interface NotificationFactory {
    fun creerNotification(destinataire: String, sujet: String, contenu: String): Notification
}
