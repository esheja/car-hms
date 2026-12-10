package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.SendHikeReminderDto
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.services.ServiceMeteo
import seg3x02.carhms.application.usecases.SendHikeReminder
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo
import seg3x02.carhms.domain.meteo.facade.MeteoFacade
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade

// Réalisation de « Envoyer le rappel » (UC 6.9), lancée par le planificateur (H5, H21, H31).
// Voir la section 6.9 du document.
class SendHikeReminderImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade,
    private val meteoFacade: MeteoFacade,
    private val serviceMeteo: ServiceMeteo,
    notificationFacade: NotificationFacade,
    serviceCourriel: ServiceCourriel,
    private val horloge: Horloge
) : SendHikeReminder {

    private val envoi = EnvoiCourriel(notificationFacade, serviceCourriel)

    override fun sendHikeReminder(command: SendHikeReminderDto) {
        val maintenant = horloge.maintenant()
        val randonnee = randonneeFacade.trouverRandonnee(command.hikeId)

        // 1. Rien à faire si la randonnée n'est pas fermée, est déjà rappelée ou n'est pas dans les 24 h
        if (!randonnee.doitRecevoirRappel(maintenant)) return

        // 2. Prévision au point de départ. Si le service météo ne répond pas, on envoie sans avertissement.
        val sentier = sentierFacade.trouverSentier(randonnee.sentierId)
            ?: throw RegleMetierException("Sentier inconnu.")
        val prevision: PrevisionMeteo? = try {
            serviceMeteo.prevision(sentier.pointDepart(), randonnee.debut.toLocalDate())
        } catch (e: Exception) {
            null
        }
        val avertissement = meteoFacade.avertissement(prevision)

        // 3. Un courriel à chaque participant confirmé
        val depart = sentier.pointDepart()
        var contenu = "Rappel : la randonnée « ${randonnee.titre} » a lieu le ${randonnee.debut.toLocalDate()} " +
            "à ${randonnee.debut.toLocalTime()} sur le sentier ${sentier.nom}. " +
            "Point de départ : ${depart.latitude}, ${depart.longitude}."
        if (avertissement != null) contenu += "\n$avertissement"
        for (inscription in inscriptionFacade.inscriptionsConfirmees(randonnee.id)) {
            val randonneur = membreFacade.trouverRandonneur(inscription.randonneurId) ?: continue
            envoi.envoyer(randonneur.courriel, "Rappel de randonnée", contenu)
        }

        // 4. On note que le rappel est fait, pour ne pas l'envoyer deux fois
        randonneeFacade.marquerRappelEnvoye(randonnee.id, avertissement != null, maintenant)
    }
}
