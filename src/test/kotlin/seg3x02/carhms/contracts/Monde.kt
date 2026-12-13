package seg3x02.carhms.contracts

import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.usecases.implementation.BrowseHikesImpl
import seg3x02.carhms.application.usecases.implementation.CancelHikeImpl
import seg3x02.carhms.application.usecases.implementation.CancelSignUpImpl
import seg3x02.carhms.application.usecases.implementation.CloseHikeImpl
import seg3x02.carhms.application.usecases.implementation.CreateHikeImpl
import seg3x02.carhms.application.usecases.implementation.RegisterHikerImpl
import seg3x02.carhms.application.usecases.implementation.SendHikeReminderImpl
import seg3x02.carhms.application.usecases.implementation.SignUpForHikeImpl
import seg3x02.carhms.application.usecases.implementation.UpdateHikerImpl
import seg3x02.carhms.contracts.stubs.*
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.entities.Role
import seg3x02.carhms.domain.identite.facade.implementation.IdentiteFacadeImpl
import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.facade.implementation.InscriptionFacadeImpl
import seg3x02.carhms.domain.membre.entities.Certification
import seg3x02.carhms.domain.membre.entities.ContactUrgence
import seg3x02.carhms.domain.membre.entities.Decharge
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import seg3x02.carhms.domain.membre.facade.implementation.MembreFacadeImpl
import seg3x02.carhms.domain.meteo.facade.implementation.MeteoFacadeImpl
import seg3x02.carhms.domain.notification.facade.implementation.NotificationFacadeImpl
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.facade.implementation.RandonneeFacadeImpl
import seg3x02.carhms.domain.rapport.facade.implementation.RapportFacadeImpl
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import seg3x02.carhms.domain.sentier.entities.Saison
import seg3x02.carhms.domain.sentier.entities.Sentier
import seg3x02.carhms.domain.sentier.facade.implementation.SentierFacadeImpl
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * L'état partagé d'un scénario : les stubs, les façades, les cas d'utilisation
 * et quelques fonctions d'aide pour préparer les données.
 * Il est remis à zéro avant chaque scénario (voir EtapesCommunes).
 */
object Monde {
    const val MOT_DE_PASSE = "MotDePasse123"
    const val ORGANISATEUR_DEFAUT = "org@cairn.ca"
    const val SENTIER_DEFAUT = "Sentier du Lac"

    // ---------- Stubs ----------
    lateinit var horloge: HorlogeStub
    lateinit var courriel: CourrielStub
    lateinit var meteo: MeteoStub
    lateinit var ccn: CcnStub
    lateinit var emetteur: EmetteurStub
    lateinit var randonnees: RandonneeRepositoryStub
    lateinit var inscriptions: InscriptionRepositoryStub
    lateinit var randonneurs: RandonneurRepositoryStub
    lateinit var codes: CodeInvitationRepositoryStub
    lateinit var sentiers: SentierRepositoryStub
    lateinit var saisons: ConfigurationSaisonsRepositoryStub
    lateinit var notifications: NotificationRepositoryStub
    lateinit var comptes: CompteRepositoryStub

    // ---------- Façades du domaine ----------
    lateinit var randonneeFacade: RandonneeFacadeImpl
    lateinit var inscriptionFacade: InscriptionFacadeImpl
    lateinit var membreFacade: MembreFacadeImpl
    lateinit var sentierFacade: SentierFacadeImpl
    lateinit var notificationFacade: NotificationFacadeImpl
    lateinit var identiteFacade: IdentiteFacadeImpl
    lateinit var meteoFacade: MeteoFacadeImpl
    lateinit var rapportFacade: RapportFacadeImpl

    // ---------- Cas d'utilisation ----------
    lateinit var createHike: CreateHikeImpl
    lateinit var browseHikes: BrowseHikesImpl
    lateinit var signUpForHike: SignUpForHikeImpl
    lateinit var cancelSignUp: CancelSignUpImpl
    lateinit var closeHike: CloseHikeImpl
    lateinit var cancelHike: CancelHikeImpl
    lateinit var registerHiker: RegisterHikerImpl
    lateinit var updateHiker: UpdateHikerImpl
    lateinit var sendHikeReminder: SendHikeReminderImpl

    // ---------- Résultats du dernier « Quand » ----------
    var erreur: Exception? = null                  // erreur levée par la dernière action (null = réussie)
    var resultat: List<HikeSummaryDto> = emptyList()
    var idCree: String? = null                    // id retourné par createHike
    var randonneeCourante: String? = null         // id de la randonnée concernée
    var courrielCourant: String? = null           // randonneur concerné (« son inscription », « elle »...)
    var inscriptionCourante: String? = null
    var statutAvant: StatutRandonnee? = null      // statut avant l'action (pour « garde son statut »)
    var nbRandonneesAvant = 0
    var nbCourrielsAvant = 0
    var personnes: List<String> = emptyList()     // personnes nommées dans le dernier « Soit » ou « Alors »
    var motif: String? = null

    // Nom utilisé dans le contrat ("H1", "Balade A") -> id de la randonnée
    val nomsRandonnees = mutableMapOf<String, String>()

    fun reinitialiser() {
        horloge = HorlogeStub(LocalDateTime.of(2026, 10, 22, 9, 0))
        courriel = CourrielStub(); meteo = MeteoStub(); ccn = CcnStub(); emetteur = EmetteurStub()
        randonnees = RandonneeRepositoryStub(); inscriptions = InscriptionRepositoryStub()
        randonneurs = RandonneurRepositoryStub(); codes = CodeInvitationRepositoryStub()
        sentiers = SentierRepositoryStub(); saisons = ConfigurationSaisonsRepositoryStub()
        notifications = NotificationRepositoryStub(); comptes = CompteRepositoryStub()

        randonneeFacade = RandonneeFacadeImpl(randonnees, RandonneeFactoryStub(), emetteur)
        inscriptionFacade = InscriptionFacadeImpl(inscriptions, InscriptionFactoryStub(), emetteur)
        membreFacade = MembreFacadeImpl(randonneurs, codes, RandonneurFactoryStub(), emetteur)
        sentierFacade = SentierFacadeImpl(sentiers, saisons, SentierFactoryStub())
        notificationFacade = NotificationFacadeImpl(notifications, NotificationFactoryStub())
        identiteFacade = IdentiteFacadeImpl(comptes, CompteFactoryStub(), HacheurStub())
        meteoFacade = MeteoFacadeImpl()
        rapportFacade = RapportFacadeImpl(randonnees, inscriptions)

        createHike = CreateHikeImpl(randonneeFacade, membreFacade, sentierFacade, ccn, horloge)
        browseHikes = BrowseHikesImpl(randonneeFacade, inscriptionFacade, membreFacade, sentierFacade)
        signUpForHike = SignUpForHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, courriel, horloge)
        cancelSignUp = CancelSignUpImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, courriel, horloge)
        closeHike = CloseHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, notificationFacade, courriel, horloge)
        cancelHike = CancelHikeImpl(randonneeFacade, inscriptionFacade, membreFacade, identiteFacade, notificationFacade, courriel, horloge)
        registerHiker = RegisterHikerImpl(membreFacade, identiteFacade, horloge)
        updateHiker = UpdateHikerImpl(membreFacade, identiteFacade, horloge)
        sendHikeReminder = SendHikeReminderImpl(
            randonneeFacade, inscriptionFacade, membreFacade, sentierFacade, meteoFacade, meteo,
            notificationFacade, courriel, horloge
        )

        erreur = null; resultat = emptyList(); idCree = null; randonneeCourante = null
        courrielCourant = null; inscriptionCourante = null; statutAvant = null
        nbRandonneesAvant = 0; nbCourrielsAvant = 0; personnes = emptyList(); motif = null
        nomsRandonnees.clear()

        // Données de base : un sentier et un organisateur pour les randonnées « par défaut »
        ajouterSentier(SENTIER_DEFAUT, Niveau.MODERE)
        organisateur(ORGANISATEUR_DEFAUT, Niveau.TRES_DIFFICILE, LocalDate.of(2030, 1, 1))
    }

    // Exécute une action (un cas d'utilisation) et garde l'erreur s'il y en a une.
    // Une NotImplementedError (TODO) n'est pas attrapée : le scénario échoue, comme voulu en TDD.
    fun executer(action: () -> Unit) {
        erreur = null
        nbRandonneesAvant = randonnees.donnees.size
        nbCourrielsAvant = courriel.envoyes.size
        try {
            action()
        } catch (e: Exception) {
            erreur = e
        }
    }

    // ---------- Conversion du texte des contrats ----------
    private val formatDateHeure = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    fun dateHeure(texte: String): LocalDateTime = LocalDateTime.parse(texte, formatDateHeure)
    fun jour(texte: String): LocalDate = LocalDate.parse(texte)

    // "confirmée", "confirmées", "en liste d'attente", "annulée", "annulées"...
    fun statutInscription(texte: String): StatutInscription = when {
        texte.startsWith("confirm") -> StatutInscription.CONFIRMEE
        texte.contains("attente") -> StatutInscription.EN_ATTENTE
        texte.startsWith("annul") -> StatutInscription.ANNULEE
        else -> throw IllegalArgumentException("Statut d'inscription inconnu : $texte")
    }

    // ---------- Sentiers ----------
    fun idSentier(nom: String) = nom.lowercase().replace(" ", "-")

    fun ajouterSentier(nom: String, difficulte: Niveau, saison: Saison = Saison.TOUTE_ANNEE, permise: Boolean = true): Sentier =
        sentiers.sauvegarder(
            Sentier(idSentier(nom), nom, difficulte, saison, permise, listOf(Coordonnee(45.5, -75.8), Coordonnee(45.6, -75.9)))
        )

    // ---------- Comptes et randonneurs ----------
    fun compte(courriel: String, role: Role = Role.RANDONNEUR): Compte =
        comptes.trouverParCourriel(courriel)
            ?: comptes.sauvegarder(Compte("compte-$courriel", courriel, HacheurStub().hacher(MOT_DE_PASSE), role))

    // Retourne le randonneur s'il existe, sinon le crée (niveau intermédiaire, adhésion active par défaut).
    fun randonneur(courriel: String, niveau: Niveau = Niveau.MODERE, adhesion: StatutAdhesion = StatutAdhesion.ACTIVE): Randonneur {
        randonneurs.trouverParCourriel(courriel)?.let { return it }
        val nom = courriel.substringBefore("@").replaceFirstChar { it.uppercase() }
        val r = Randonneur(
            "rand-$courriel", compte(courriel).id, courriel, nom, "613-555-0100", "1 rue Principale, Ottawa",
            LocalDate.of(1995, 1, 1), ContactUrgence("Contact de $nom", "613-555-0101"),
            Decharge(LocalDate.of(2026, 1, 1)), niveau, "CODE-$courriel", adhesion
        )
        return randonneurs.sauvegarder(r)
    }

    fun organisateur(courriel: String, niveauOrganisateur: Niveau, expiration: LocalDate,
                     adhesion: StatutAdhesion = StatutAdhesion.ACTIVE): Randonneur {
        val r = randonneur(courriel, Niveau.TRES_DIFFICILE, adhesion)
        r.certifier(Certification("CERT-$courriel", LocalDate.of(2025, 1, 1), expiration), niveauOrganisateur)
        return randonneurs.sauvegarder(r)
    }

    fun administrateur(courriel: String): Compte = compte(courriel, Role.ADMINISTRATEUR)

    fun idRandonneur(courriel: String): String = randonneur(courriel).id

    // ---------- Randonnées ----------
    fun idRandonnee(nom: String): String = nomsRandonnees[nom] ?: nom

    fun randonneeNommee(nom: String): Randonnee =
        randonnees.trouver(idRandonnee(nom)) ?: throw IllegalStateException("Randonnée inconnue dans le test : $nom")

    // Crée directement une randonnée dans le dépôt (sans passer par le cas d'utilisation).
    // L'id est le nom utilisé dans le contrat, par exemple "H1".
    fun randonnee(
        nom: String,
        statut: StatutRandonnee = StatutRandonnee.OUVERTE,
        difficulte: Niveau = Niveau.MODERE,
        capacite: Int = 10,
        debut: LocalDateTime = horloge.actuel.plusDays(30),
        dureeMinutes: Int = 180,
        dateLimite: LocalDateTime = debut.minusDays(1),
        organisateurId: String = idRandonneur(ORGANISATEUR_DEFAUT),
        sentierId: String = idSentier(SENTIER_DEFAUT)
    ): Randonnee {
        val r = Randonnee(nom, nom, "Description de $nom", sentierId, organisateurId,
            debut, dureeMinutes, dateLimite, capacite, difficulte, statut)
        r.enregistrerCreation(ORGANISATEUR_DEFAUT, horloge.actuel)
        nomsRandonnees[nom] = nom
        return randonnees.sauvegarder(r)
    }

    // Remplace une randonnée par une copie modifiée (utile pour préparer un scénario).
    fun modifierRandonnee(
        nom: String,
        statut: StatutRandonnee? = null,
        capacite: Int? = null,
        debut: LocalDateTime? = null,
        dureeMinutes: Int? = null,
        dateLimite: LocalDateTime? = null,
        organisateurId: String? = null
    ): Randonnee {
        val a = randonneeNommee(nom)
        val nouveauDebut = debut ?: a.debut
        val r = Randonnee(a.id, a.titre, a.description, a.sentierId, organisateurId ?: a.organisateurId,
            nouveauDebut, dureeMinutes ?: a.dureeMinutes, dateLimite ?: a.dateLimite,
            capacite ?: a.capacite, a.difficulte, statut ?: a.statut)
        r.enregistrerCreation(ORGANISATEUR_DEFAUT, horloge.actuel)
        if (a.rappelEnvoye) r.marquerRappelEnvoye()
        return randonnees.sauvegarder(r)
    }

    // ---------- Inscriptions ----------
    // Crée directement une inscription. Si la dernière place est prise, la randonnée devient complète.
    fun inscrire(courriel: String, nomRandonnee: String, statut: StatutInscription): Inscription {
        val randonnee = randonneeNommee(nomRandonnee)
        val inscription = Inscription("insc-${inscriptions.donnees.size + 1}", randonnee.id, idRandonneur(courriel),
            statut, horloge.maintenant())
        inscriptions.sauvegarder(inscription)
        val confirmees = inscriptions.trouverParRandonnee(randonnee.id).count { it.statut == StatutInscription.CONFIRMEE }
        if (randonnee.statut == StatutRandonnee.OUVERTE && confirmees >= randonnee.capacite)
            modifierRandonnee(nomRandonnee, statut = StatutRandonnee.COMPLETE)
        return inscription
    }

    // Remplit les places restantes avec d'autres participants confirmés.
    fun remplirPlaces(nomRandonnee: String) {
        var n = 1
        while (placesRestantes(nomRandonnee) > 0) inscrire("participant${n++}@example.com", nomRandonnee, StatutInscription.CONFIRMEE)
    }

    fun placesRestantes(nomRandonnee: String): Int = inscriptionFacade.placesRestantes(randonneeNommee(nomRandonnee))

    // Dernière inscription de ce randonneur à cette randonnée.
    fun inscriptionDe(courriel: String, nomRandonnee: String): Inscription? {
        val idR = randonneurs.trouverParCourriel(courriel)?.id ?: return null
        return inscriptions.trouverParRandonnee(idRandonnee(nomRandonnee))
            .filter { it.randonneurId == idR }
            .maxByOrNull { it.dateInscription }
    }

    fun positionDe(courriel: String, nomRandonnee: String): Int =
        inscriptionDe(courriel, nomRandonnee)?.let { inscriptionFacade.position(it) } ?: 0

    // Prépare l'action sur une randonnée : on note laquelle et son statut avant l'action.
    fun viser(nomRandonnee: String) {
        randonneeCourante = idRandonnee(nomRandonnee)
        statutAvant = randonnees.trouver(randonneeCourante!!)?.statut
    }
}
