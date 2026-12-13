package seg3x02.carhms.domain.randonnee.entities

import seg3x02.carhms.domain.commun.AUTEUR_SYSTEME
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import java.time.LocalDateTime

/**
 * Racine de l'agrégat Randonnée.
 * Elle contrôle son statut : on ne peut le changer qu'avec les méthodes ci-dessous.
 * rappelEnvoye, motifAnnulation et historique peuvent être donnés pour reconstruire
 * une randonnée lue dans la base (livrable 3).
 */
class Randonnee(
    val id: String,
    val titre: String,
    val description: String,
    val sentierId: String,
    val organisateurId: String,
    val debut: LocalDateTime,
    val dureeMinutes: Int,
    val dateLimite: LocalDateTime,
    val capacite: Int,
    val difficulte: Niveau,                       // copie de la difficulté du sentier (H25)
    statutInitial: StatutRandonnee = StatutRandonnee.OUVERTE,
    rappelEnvoye: Boolean = false,
    motifAnnulation: String? = null,
    historique: List<ChangementStatut> = emptyList()
) {
    var statut: StatutRandonnee = statutInitial
        private set
    var rappelEnvoye: Boolean = rappelEnvoye
        private set
    var motifAnnulation: String? = motifAnnulation
        private set

    // Historique des changements de statut (agrégation 1..*).
    private val changements = historique.toMutableList()
    val historique: List<ChangementStatut> get() = changements.toList()

    // Heure de fin prévue, calculée avec la durée.
    fun fin(): LocalDateTime = debut.plusMinutes(dureeMinutes.toLong())

    // Vrai si les deux randonnées ont lieu en même temps (H28).
    fun chevauche(autre: Randonnee): Boolean =
        debut.isBefore(autre.fin()) && autre.debut.isBefore(fin())

    // On peut s'inscrire ou annuler seulement avant la date limite,
    // et seulement si la randonnée est ouverte ou complète (H32).
    fun accepteInscriptions(maintenant: LocalDateTime): Boolean =
        (statut == StatutRandonnee.OUVERTE || statut == StatutRandonnee.COMPLETE) &&
                maintenant.isBefore(dateLimite)

    // Appelée une fois à la création pour garder qui a créé la randonnée.
    fun enregistrerCreation(auteur: String, maintenant: LocalDateTime) {
        changements.add(ChangementStatut(statut, auteur, maintenant))
    }

    // La dernière place vient d'être prise.
    fun marquerComplete(auteur: String, maintenant: LocalDateTime) {
        if (statut == StatutRandonnee.OUVERTE) changerStatut(StatutRandonnee.COMPLETE, auteur, maintenant)
    }

    // Une place s'est libérée et personne n'attend (H6).
    fun rouvrir(auteur: String, maintenant: LocalDateTime) {
        if (statut == StatutRandonnee.COMPLETE) changerStatut(StatutRandonnee.OUVERTE, auteur, maintenant)
    }

    // Fermeture automatique à la date limite (UC 6.8).
    fun fermer(maintenant: LocalDateTime) {
        if (statut != StatutRandonnee.OUVERTE && statut != StatutRandonnee.COMPLETE)
            throw RegleMetierException("Seule une randonnée ouverte ou complète peut être fermée.")
        if (maintenant.isBefore(dateLimite))
            throw RegleMetierException("La date limite d'inscription n'est pas encore arrivée.")
        changerStatut(StatutRandonnee.FERMEE, AUTEUR_SYSTEME, maintenant)
    }

    // Passage à « terminée » une fois la randonnée finie (H4).
    fun terminer(maintenant: LocalDateTime) {
        if (statut != StatutRandonnee.FERMEE)
            throw RegleMetierException("Seule une randonnée fermée peut devenir terminée.")
        if (maintenant.isBefore(fin()))
            throw RegleMetierException("La randonnée n'est pas encore passée.")
        changerStatut(StatutRandonnee.TERMINEE, AUTEUR_SYSTEME, maintenant)
    }

    // Annulation avec un motif obligatoire, avant le début (UC 6.11).
    fun annuler(auteur: String, motif: String, maintenant: LocalDateTime) {
        if (motif.isBlank())
            throw RegleMetierException("Le motif d'annulation est obligatoire.")
        if (statut == StatutRandonnee.ANNULEE || statut == StatutRandonnee.TERMINEE)
            throw RegleMetierException("La randonnée est déjà annulée ou terminée.")
        if (!maintenant.isBefore(debut))
            throw RegleMetierException("La randonnée a déjà commencé.")
        motifAnnulation = motif
        changerStatut(StatutRandonnee.ANNULEE, auteur, maintenant, motif)
    }

    // Le rappel part pour une randonnée fermée, non annulée, qui commence dans 24 heures ou moins,
    // et une seule fois (H21, H31).
    fun doitRecevoirRappel(maintenant: LocalDateTime): Boolean =
        statut == StatutRandonnee.FERMEE && !rappelEnvoye &&
                debut.isAfter(maintenant) && !debut.isAfter(maintenant.plusHours(24))

    // Le rappel n'est envoyé qu'une seule fois (H21).
    fun marquerRappelEnvoye() {
        rappelEnvoye = true
    }

    private fun changerStatut(nouveau: StatutRandonnee, auteur: String, maintenant: LocalDateTime, motif: String? = null) {
        statut = nouveau
        changements.add(ChangementStatut(nouveau, auteur, maintenant, motif))
    }
}