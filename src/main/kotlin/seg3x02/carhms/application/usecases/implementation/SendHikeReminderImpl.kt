package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.SendHikeReminderDto
import seg3x02.carhms.application.services.ServiceMeteo
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.meteo.facade.MeteoFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import seg3x02.carhms.application.usecases.SendHikeReminder

// Réalisation du cas d'utilisation. Vide pour l'instant (développement piloté par les tests) :
// les contrats doivent d'abord échouer. Implémentée à l'étape suivante.
class SendHikeReminderImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade,
    private val meteoFacade: MeteoFacade,
    private val serviceMeteo: ServiceMeteo,
    private val notificationFacade: NotificationFacade,
    private val serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : SendHikeReminder {
    override fun sendHikeReminder(command: SendHikeReminderDto) {
        TODO("À implémenter")
    }
}
