package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.usecases.BrowseHikes
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade

// Réalisation de « Parcourir les randonnées » (UC 6.4). Lecture seulement : aucun événement.
class BrowseHikesImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade
) : BrowseHikes {

    override fun browseHikes(query: BrowseHikesQueryDto): List<HikeSummaryDto> {
        // 1. Randonnées ouvertes et complètes, déjà triées par date (H32)
        var liste = randonneeFacade.randonneesVisibles()

        // 2. Les filtres choisis par le visiteur (tous optionnels)
        query.trailName?.let { nom ->
            liste = liste.filter { nomSentier(it).equals(nom, ignoreCase = true) }
        }
        query.date?.let { jour -> liste = liste.filter { it.debut.toLocalDate() == jour } }
        query.difficulty?.let { texte ->
            val difficulte = Niveau.depuisTexte(texte)
            liste = liste.filter { it.difficulte == difficulte }
        }
        // Filtre « Pour moi » (H3) : seulement ce que le randonneur connecté a le droit de faire
        if (query.forMeOnly) {
            val courriel = query.requesterEmail ?: throw RegleMetierException("Le filtre « Pour moi » exige d'être connecté.")
            val randonneur = membreFacade.trouverParCourriel(courriel) ?: throw RegleMetierException("Randonneur inconnu.")
            liste = liste.filter { membreFacade.peutSInscrire(randonneur.id, it.difficulte) }
        }

        // 3. Résumé à afficher : seulement le nom de l'organisateur, pas ses coordonnées (H30)
        return liste.map { versResume(it) }
    }

    private fun nomSentier(randonnee: Randonnee): String = sentierFacade.trouverSentier(randonnee.sentierId)?.nom ?: ""

    private fun versResume(r: Randonnee) = HikeSummaryDto(
        hikeId = r.id,
        title = r.titre,
        trailName = nomSentier(r),
        startDateTime = r.debut,
        difficulty = r.difficulte.difficulte,
        organizerName = membreFacade.trouverRandonneur(r.organisateurId)?.nom ?: "",
        remainingPlaces = inscriptionFacade.placesRestantes(r),
        waitlistOnly = r.statut == StatutRandonnee.COMPLETE,
        status = r.statut.libelle
    )
}
