package seg3x02.carhms.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import seg3x02.carhms.application.services.Horloge
import seg3x02.carhms.application.services.ServiceCcn
import seg3x02.carhms.application.services.ServiceCourriel
import seg3x02.carhms.application.services.ServiceMeteo
import seg3x02.carhms.application.usecases.*
import seg3x02.carhms.application.usecases.implementation.*
import seg3x02.carhms.domain.commun.EmetteurEvenements
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.identite.facade.implementation.IdentiteFacadeImpl
import seg3x02.carhms.domain.identite.factories.CompteFactory
import seg3x02.carhms.domain.identite.repositories.CompteRepository
import seg3x02.carhms.domain.identite.services.HacheurMotDePasse
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.inscription.facade.implementation.InscriptionFacadeImpl
import seg3x02.carhms.domain.inscription.factories.InscriptionFactory
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.membre.facade.implementation.MembreFacadeImpl
import seg3x02.carhms.domain.membre.factories.RandonneurFactory
import seg3x02.carhms.domain.membre.repositories.CodeInvitationRepository
import seg3x02.carhms.domain.membre.repositories.RandonneurRepository
import seg3x02.carhms.domain.meteo.facade.MeteoFacade
import seg3x02.carhms.domain.meteo.facade.implementation.MeteoFacadeImpl
import seg3x02.carhms.domain.notification.facade.NotificationFacade
import seg3x02.carhms.domain.notification.facade.implementation.NotificationFacadeImpl
import seg3x02.carhms.domain.notification.factories.NotificationFactory
import seg3x02.carhms.domain.notification.repositories.NotificationRepository
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.randonnee.facade.implementation.RandonneeFacadeImpl
import seg3x02.carhms.domain.randonnee.factories.RandonneeFactory
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository
import seg3x02.carhms.domain.rapport.facade.RapportFacade
import seg3x02.carhms.domain.rapport.facade.implementation.RapportFacadeImpl
import seg3x02.carhms.domain.sentier.facade.SentierFacade
import seg3x02.carhms.domain.sentier.facade.implementation.SentierFacadeImpl
import seg3x02.carhms.domain.sentier.factories.SentierFactory
import seg3x02.carhms.domain.sentier.repositories.ConfigurationSaisonsRepository
import seg3x02.carhms.domain.sentier.repositories.SentierRepository
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * Assemble les couches : Spring crée les façades et les cas d'utilisation
 * et leur injecte les dépôts, fabriques et services (inversion des dépendances).
 * Le domaine et l'application n'ont aucune annotation Spring.
 */
@Configuration
@EnableScheduling
class ConfigurationApplication {

    // ---------- Façades du domaine ----------

    @Bean
    fun randonneeFacade(depot: RandonneeRepository, fabrique: RandonneeFactory, emetteur: EmetteurEvenements): RandonneeFacade =
        RandonneeFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun inscriptionFacade(depot: InscriptionRepository, fabrique: InscriptionFactory, emetteur: EmetteurEvenements): InscriptionFacade =
        InscriptionFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun membreFacade(
        depot: RandonneurRepository, codes: CodeInvitationRepository,
        fabrique: RandonneurFactory, emetteur: EmetteurEvenements
    ): MembreFacade = MembreFacadeImpl(depot, codes, fabrique, emetteur)

    @Bean
    fun sentierFacade(depot: SentierRepository, saisons: ConfigurationSaisonsRepository, fabrique: SentierFactory): SentierFacade =
        SentierFacadeImpl(depot, saisons, fabrique)

    @Bean
    fun notificationFacade(depot: NotificationRepository, fabrique: NotificationFactory): NotificationFacade =
        NotificationFacadeImpl(depot, fabrique)

    @Bean
    fun identiteFacade(depot: CompteRepository, fabrique: CompteFactory, hacheur: HacheurMotDePasse): IdentiteFacade =
        IdentiteFacadeImpl(depot, fabrique, hacheur)

    @Bean
    fun meteoFacade(): MeteoFacade = MeteoFacadeImpl()

    @Bean
    fun rapportFacade(randonnees: RandonneeRepository, inscriptions: InscriptionRepository): RapportFacade =
        RapportFacadeImpl(randonnees, inscriptions)

    // ---------- Cas d'utilisation ----------

    @Bean
    fun browseHikes(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade,
        membreFacade: MembreFacade, sentierFacade: SentierFacade
    ): BrowseHikes = BrowseHikesImpl(randonneeFacade, inscriptionFacade, membreFacade, sentierFacade)

    @Bean
    fun registerHiker(membreFacade: MembreFacade, identiteFacade: IdentiteFacade, horloge: Horloge): RegisterHiker =
        RegisterHikerImpl(membreFacade, identiteFacade, horloge)

    @Bean
    fun updateHiker(membreFacade: MembreFacade, identiteFacade: IdentiteFacade, horloge: Horloge): UpdateHiker =
        UpdateHikerImpl(membreFacade, identiteFacade, horloge)

    @Bean
    fun createHike(
        randonneeFacade: RandonneeFacade, membreFacade: MembreFacade, sentierFacade: SentierFacade,
        serviceCcn: ServiceCcn, horloge: Horloge
    ): CreateHike = CreateHikeImpl(randonneeFacade, membreFacade, sentierFacade, serviceCcn, horloge)

    @Bean
    fun signUpForHike(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade, membreFacade: MembreFacade,
        notificationFacade: NotificationFacade, serviceCourriel: ServiceCourriel, horloge: Horloge
    ): SignUpForHike = SignUpForHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, serviceCourriel, horloge)

    @Bean
    fun cancelSignUp(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade, membreFacade: MembreFacade,
        notificationFacade: NotificationFacade, serviceCourriel: ServiceCourriel, horloge: Horloge
    ): CancelSignUp = CancelSignUpImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, serviceCourriel, horloge)

    @Bean
    fun closeHike(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade, membreFacade: MembreFacade,
        notificationFacade: NotificationFacade, serviceCourriel: ServiceCourriel, horloge: Horloge
    ): CloseHike = CloseHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, serviceCourriel, horloge)

    @Bean
    fun cancelHike(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade, membreFacade: MembreFacade,
        identiteFacade: IdentiteFacade, notificationFacade: NotificationFacade,
        serviceCourriel: ServiceCourriel, horloge: Horloge
    ): CancelHike = CancelHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, identiteFacade,
        notificationFacade, serviceCourriel, horloge)

    @Bean
    fun sendHikeReminder(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade, membreFacade: MembreFacade,
        sentierFacade: SentierFacade, meteoFacade: MeteoFacade, serviceMeteo: ServiceMeteo,
        notificationFacade: NotificationFacade, serviceCourriel: ServiceCourriel, horloge: Horloge
    ): SendHikeReminder = SendHikeReminderImpl(randonneeFacade, inscriptionFacade, membreFacade, sentierFacade,
        meteoFacade, serviceMeteo, notificationFacade, serviceCourriel, horloge)

    @Bean
    fun generateTrailUsageReport(
        rapportFacade: RapportFacade, sentierFacade: SentierFacade, identiteFacade: IdentiteFacade
    ): GenerateTrailUsageReport = GenerateTrailUsageReportImpl(rapportFacade, sentierFacade, identiteFacade)
    @Bean
    fun viewInformation(
        randonneeFacade: RandonneeFacade, inscriptionFacade: InscriptionFacade,
        membreFacade: MembreFacade, sentierFacade: SentierFacade
    ): ViewInformation = ViewInformationImpl(randonneeFacade, inscriptionFacade, membreFacade, sentierFacade)
}