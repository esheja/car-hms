package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.domain.notification.facade.NotificationFacade

/**
 * Petite classe d'aide utilisée par plusieurs cas d'utilisation.
 * Elle enregistre chaque courriel comme une Notification, puis essaie de l'envoyer.
 * Si le service de courriel ne répond pas, la notification est marquée « à renvoyer » (H20)
 * et le cas d'utilisation continue normalement.
 */
class EnvoiCourriel(
    private val notificationFacade: NotificationFacade,
    private val serviceCourriel: ServiceCourriel
) {
    fun envoyer(destinataire: String, sujet: String, contenu: String) {
        val notification = notificationFacade.creerNotification(destinataire, sujet, contenu)
        try {
            serviceCourriel.envoyer(destinataire, sujet, contenu)
            notificationFacade.marquerEnvoyee(notification.id)
        } catch (e: Exception) {
            notificationFacade.marquerARenvoyer(notification.id)
        }
    }
}
