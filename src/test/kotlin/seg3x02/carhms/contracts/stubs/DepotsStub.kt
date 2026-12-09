package seg3x02.carhms.contracts.stubs

import seg3x02.carhms.domain.identite.entities.Compte
import seg3x02.carhms.domain.identite.repositories.CompteRepository
import seg3x02.carhms.domain.inscription.entities.Inscription
import seg3x02.carhms.domain.inscription.repositories.InscriptionRepository
import seg3x02.carhms.domain.membre.entities.CodeInvitation
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.repositories.CodeInvitationRepository
import seg3x02.carhms.domain.membre.repositories.RandonneurRepository
import seg3x02.carhms.domain.notification.entities.Notification
import seg3x02.carhms.domain.notification.repositories.NotificationRepository
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository
import seg3x02.carhms.domain.sentier.entities.ConfigurationSaisons
import seg3x02.carhms.domain.sentier.entities.Sentier
import seg3x02.carhms.domain.sentier.repositories.ConfigurationSaisonsRepository
import seg3x02.carhms.domain.sentier.repositories.SentierRepository

// Dépôts en mémoire pour les tests : une simple Map par agrégat.
// Les vrais dépôts (base de données) viendront au livrable 3.

class RandonneeRepositoryStub : RandonneeRepository {
    val donnees = linkedMapOf<String, Randonnee>()
    override fun sauvegarder(randonnee: Randonnee): Randonnee { donnees[randonnee.id] = randonnee; return randonnee }
    override fun trouver(id: String): Randonnee? = donnees[id]
    override fun trouverToutes(): List<Randonnee> = donnees.values.toList()
    override fun trouverParOrganisateur(organisateurId: String): List<Randonnee> =
        donnees.values.filter { it.organisateurId == organisateurId }
}

class InscriptionRepositoryStub : InscriptionRepository {
    val donnees = linkedMapOf<String, Inscription>()
    override fun sauvegarder(inscription: Inscription): Inscription { donnees[inscription.id] = inscription; return inscription }
    override fun trouver(id: String): Inscription? = donnees[id]
    override fun trouverParRandonnee(randonneeId: String): List<Inscription> = donnees.values.filter { it.randonneeId == randonneeId }
    override fun trouverParRandonneur(randonneurId: String): List<Inscription> = donnees.values.filter { it.randonneurId == randonneurId }
}

class RandonneurRepositoryStub : RandonneurRepository {
    val donnees = linkedMapOf<String, Randonneur>()
    override fun sauvegarder(randonneur: Randonneur): Randonneur { donnees[randonneur.id] = randonneur; return randonneur }
    override fun trouver(id: String): Randonneur? = donnees[id]
    override fun trouverParCourriel(courriel: String): Randonneur? = donnees.values.firstOrNull { it.courriel == courriel }
}

class CodeInvitationRepositoryStub : CodeInvitationRepository {
    val donnees = linkedMapOf<String, CodeInvitation>()
    override fun sauvegarder(code: CodeInvitation): CodeInvitation { donnees[code.code] = code; return code }
    override fun trouver(code: String): CodeInvitation? = donnees[code]
}

class SentierRepositoryStub : SentierRepository {
    val donnees = linkedMapOf<String, Sentier>()
    override fun sauvegarder(sentier: Sentier): Sentier { donnees[sentier.id] = sentier; return sentier }
    override fun trouver(id: String): Sentier? = donnees[id]
    override fun trouverTous(): List<Sentier> = donnees.values.toList()
}

class ConfigurationSaisonsRepositoryStub : ConfigurationSaisonsRepository {
    private var configuration = ConfigurationSaisons()
    override fun obtenir(): ConfigurationSaisons = configuration
    override fun sauvegarder(configuration: ConfigurationSaisons) { this.configuration = configuration }
}

class NotificationRepositoryStub : NotificationRepository {
    val donnees = linkedMapOf<String, Notification>()
    override fun sauvegarder(notification: Notification): Notification { donnees[notification.id] = notification; return notification }
    override fun trouver(id: String): Notification? = donnees[id]
    override fun trouverToutes(): List<Notification> = donnees.values.toList()
}

class CompteRepositoryStub : CompteRepository {
    val donnees = linkedMapOf<String, Compte>()
    override fun sauvegarder(compte: Compte): Compte { donnees[compte.id] = compte; return compte }
    override fun trouver(id: String): Compte? = donnees[id]
    override fun trouverParCourriel(courriel: String): Compte? = donnees.values.firstOrNull { it.courriel == courriel }
}
