package seg3x02.carhms.domain.notification.facade.implementation

import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.notification.entities.Notification
import seg3x02.carhms.domain.notification.entities.StatutEnvoi
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.notification.factories.NotificationFactory
import seg3x02.carhms.domain.notification.repositories.NotificationRepository

class NotificationFacadeImpl(
    private val notificationRepository: NotificationRepository,
    private val notificationFactory: NotificationFactory
) : NotificationFacade {

    override fun creerNotification(destinataire: String, sujet: String, contenu: String): Notification =
        notificationRepository.sauvegarder(notificationFactory.creerNotification(destinataire, sujet, contenu))

    override fun marquerEnvoyee(id: String) {
        val notification = obtenir(id)
        notification.marquerEnvoyee()
        notificationRepository.sauvegarder(notification)
    }

    override fun marquerARenvoyer(id: String) {
        val notification = obtenir(id)
        notification.marquerARenvoyer()
        notificationRepository.sauvegarder(notification)
    }

    override fun aRenvoyer(): List<Notification> =
        notificationRepository.trouverToutes().filter { it.statut == StatutEnvoi.A_RENVOYER }

    private fun obtenir(id: String): Notification =
        notificationRepository.trouver(id) ?: throw RegleMetierException("Notification inconnue.")
}
