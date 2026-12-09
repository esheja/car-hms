package seg3x02.carhms.domain.notification.facade

import seg3x02.carhms.domain.notification.entities.Notification

// Ce que le sous-domaine Notifications offre. L'envoi réel passe par le service de courriel.
interface NotificationFacade {
    fun creerNotification(destinataire: String, sujet: String, contenu: String): Notification
    fun marquerEnvoyee(id: String)
    fun marquerARenvoyer(id: String)
    fun aRenvoyer(): List<Notification>
}
