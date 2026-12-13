package seg3x02.carhms.domain.randonnee.facade.implementation

import seg3x02.carhms.domain.commun.EmetteurEvenements
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.randonnee.entities.NouvelleRandonnee
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.events.RandonneeAnnulee
import seg3x02.carhms.domain.randonnee.events.RandonneeCreee
import seg3x02.carhms.domain.randonnee.events.RappelEnvoye
import seg3x02.carhms.domain.randonnee.events.StatutRandonneeChange
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.randonnee.factories.RandonneeFactory
import seg3x02.carhms.domain.randonnee.repositories.RandonneeRepository
import java.time.LocalDateTime

class RandonneeFacadeImpl(
    private val randonneeRepository: RandonneeRepository,
    private val randonneeFactory: RandonneeFactory,
    private val emetteur: EmetteurEvenements
) : RandonneeFacade {

    override fun creerRandonnee(infos: NouvelleRandonnee, difficulte: Niveau, auteur: String, maintenant: LocalDateTime): String {
        // Champs obligatoires et valeurs simples
        if (infos.titre.isBlank()) throw RegleMetierException("Le titre est obligatoire.")
        if (infos.capacite <= 0) throw RegleMetierException("La capacité doit être plus grande que 0.")
        if (infos.dureeMinutes <= 0) throw RegleMetierException("La durée doit être plus grande que 0.")

        // 2. Date limite : après maintenant, avant le début, au plus 2 semaines avant (H7)
        if (!infos.dateLimite.isAfter(maintenant))
            throw RegleMetierException("La date limite doit être dans le futur.")
        if (!infos.dateLimite.isBefore(infos.debut))
            throw RegleMetierException("La date limite doit être avant le début de la randonnée.")
        if (infos.dateLimite.isBefore(infos.debut.minusWeeks(2)))
            throw RegleMetierException("La date limite dépasse deux semaines avant la randonnée.")

        // 3. Création avec la fabrique (nouvel id, difficulté copiée du sentier)
        val randonnee = randonneeFactory.creerRandonnee(infos, difficulte)

        // 4. L'organisateur ne peut pas diriger deux randonnées en même temps (H28)
        val conflit = randonneeRepository.trouverParOrganisateur(infos.organisateurId)
            .any { it.statut != StatutRandonnee.ANNULEE && it.chevauche(randonnee) }
        if (conflit) throw RegleMetierException("Conflit d'horaire : l'organisateur dirige déjà une randonnée à ce moment.")

        // 5. On garde l'auteur, on sauvegarde et on émet l'événement
        randonnee.enregistrerCreation(auteur, maintenant)
        randonneeRepository.sauvegarder(randonnee)
        emetteur.emettre(RandonneeCreee(randonnee.id, randonnee.organisateurId, maintenant))
        return randonnee.id
    }

    override fun trouverRandonnee(id: String): Randonnee = obtenir(id)

    override fun randonneesVisibles(): List<Randonnee> =
        randonneeRepository.trouverToutes()
            .filter { it.statut == StatutRandonnee.OUVERTE || it.statut == StatutRandonnee.COMPLETE }
            .sortedBy { it.debut }
    override fun randonneesDeLOrganisateur(organisateurId: String): List<Randonnee> =
        randonneeRepository.trouverParOrganisateur(organisateurId).sortedBy { it.debut }

    override fun marquerComplete(id: String, auteur: String, maintenant: LocalDateTime) {
        val randonnee = obtenir(id)
        if (randonnee.statut != StatutRandonnee.OUVERTE) return   // rien à faire
        randonnee.marquerComplete(auteur, maintenant)
        sauvegarderEtEmettre(randonnee, auteur, maintenant)
    }

    override fun rouvrir(id: String, auteur: String, maintenant: LocalDateTime) {
        val randonnee = obtenir(id)
        if (randonnee.statut != StatutRandonnee.COMPLETE) return  // rien à faire
        randonnee.rouvrir(auteur, maintenant)
        sauvegarderEtEmettre(randonnee, auteur, maintenant)
    }

    override fun fermerRandonnee(id: String, maintenant: LocalDateTime) {
        val randonnee = obtenir(id)
        randonnee.fermer(maintenant)
        sauvegarderEtEmettre(randonnee, randonnee.historique.last().auteur, maintenant)
    }

    override fun terminerRandonnee(id: String, maintenant: LocalDateTime) {
        val randonnee = obtenir(id)
        randonnee.terminer(maintenant)
        sauvegarderEtEmettre(randonnee, randonnee.historique.last().auteur, maintenant)
    }

    override fun annulerRandonnee(
        id: String, acteurId: String?, estAdministrateur: Boolean,
        auteur: String, motif: String, maintenant: LocalDateTime
    ) {
        val randonnee = obtenir(id)
        // Un organisateur peut annuler seulement ses propres randonnées (H10)
        if (!estAdministrateur && randonnee.organisateurId != acteurId)
            throw RegleMetierException("Seul l'organisateur de la randonnée ou un administrateur peut l'annuler.")
        randonnee.annuler(auteur, motif, maintenant)
        randonneeRepository.sauvegarder(randonnee)
        emetteur.emettre(RandonneeAnnulee(id, auteur, motif, maintenant))
    }

    override fun marquerRappelEnvoye(id: String, avecAvertissement: Boolean, maintenant: LocalDateTime) {
        val randonnee = obtenir(id)
        randonnee.marquerRappelEnvoye()
        randonneeRepository.sauvegarder(randonnee)
        emetteur.emettre(RappelEnvoye(id, avecAvertissement, maintenant))
    }

    // Trouve la randonnée ou lance une erreur si elle n'existe pas.
    private fun obtenir(id: String): Randonnee =
        randonneeRepository.trouver(id) ?: throw RegleMetierException("Randonnée inconnue : $id")

    // Sauvegarde la randonnée et émet l'événement de changement de statut.
    private fun sauvegarderEtEmettre(randonnee: Randonnee, auteur: String, maintenant: LocalDateTime) {
        randonneeRepository.sauvegarder(randonnee)
        emetteur.emettre(StatutRandonneeChange(randonnee.id, randonnee.statut, auteur, maintenant))
    }
}
