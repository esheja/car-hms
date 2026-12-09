package seg3x02.carhms.contracts.stubs

import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.entities.Role
import seg3x02.carhms.domain.identite.factories.CompteFactory
import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.factories.InscriptionFactory
import seg3x02.carhms.domain.membre.entities.Decharge
import seg3x02.carhms.domain.membre.entities.NouveauRandonneur
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.factories.RandonneurFactory
import seg3x02.carhms.domain.notification.entities.Notification
import seg3x02.carhms.domain.notification.factories.NotificationFactory
import seg3x02.carhms.domain.randonnee.entities.NouvelleRandonnee
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.factories.RandonneeFactory
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.Sentier
import seg3x02.carhms.domain.sentier.factories.SentierFactory
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

// Fabriques pour les tests : elles créent les objets avec un nouvel id (UUID).

class RandonneeFactoryStub : RandonneeFactory {
    override fun creerRandonnee(infos: NouvelleRandonnee, difficulte: Niveau): Randonnee =
        Randonnee(
            UUID.randomUUID().toString(), infos.titre, infos.description, infos.sentierId, infos.organisateurId,
            infos.debut, infos.dureeMinutes, infos.dateLimite, infos.capacite, difficulte
        )
}

class InscriptionFactoryStub : InscriptionFactory {
    override fun creerInscription(randonneeId: String, randonneurId: String, statut: StatutInscription, maintenant: LocalDateTime) =
        Inscription(UUID.randomUUID().toString(), randonneeId, randonneurId, statut, maintenant)
}

class RandonneurFactoryStub : RandonneurFactory {
    override fun creerRandonneur(infos: NouveauRandonneur, compteId: String, aujourdHui: LocalDate) =
        Randonneur(
            UUID.randomUUID().toString(), compteId, infos.courriel, infos.nom, infos.telephone, infos.adresse,
            infos.dateNaissance, infos.contactUrgence, Decharge(aujourdHui, infos.nomTuteur), infos.niveau, infos.codeInvitation
        )
}

class CompteFactoryStub : CompteFactory {
    override fun creerCompte(courriel: String, motDePasse: String, role: Role) =
        Compte(UUID.randomUUID().toString(), courriel, Compte.hacher(motDePasse), role)
}

class SentierFactoryStub : SentierFactory {
    override fun creerSentier(donnees: DonneesSentier) =
        Sentier(donnees.id, donnees.nom, donnees.difficulte, donnees.saison, donnees.randonneePermise, donnees.trace)
}

class NotificationFactoryStub : NotificationFactory {
    override fun creerNotification(destinataire: String, sujet: String, contenu: String) =
        Notification(UUID.randomUUID().toString(), destinataire, sujet, contenu)
}
