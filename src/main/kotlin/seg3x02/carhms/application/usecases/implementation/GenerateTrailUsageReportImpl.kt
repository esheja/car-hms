package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3x02.carhms.application.dtos.responses.TrailUsageReportDto
import seg3x02.carhms.application.usecases.GenerateTrailUsageReport
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.identite.facade.IdentiteFacade
import seg3x02.carhms.domain.rapport.facade.RapportFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade

// Réalisation de « Générer un rapport d'utilisation des sentiers » (livrable 3).
// Lecture seulement : aucun événement, rien n'est modifié.
class GenerateTrailUsageReportImpl(
    private val rapportFacade: RapportFacade,
    private val sentierFacade: SentierFacade,
    private val identiteFacade: IdentiteFacade
) : GenerateTrailUsageReport {

    override fun generateReport(query: GenerateTrailUsageReportDto): TrailUsageReportDto {
        // 1. Seul un administrateur peut générer un rapport
        if (!identiteFacade.estAdministrateur(query.adminEmail))
            throw RegleMetierException("Seul un administrateur peut générer un rapport.")

        // 2. Le sentier doit exister
        val sentier = sentierFacade.trouverSentier(query.trailId)
            ?: throw RegleMetierException("Sentier inconnu.")

        // 3. Le calcul est fait dans le sous-domaine Rapport
        val rapport = rapportFacade.genererRapport(sentier.id, query.startDate, query.endDate)

        return TrailUsageReportDto(
            trailId = sentier.id,
            trailName = sentier.nom,
            startDate = rapport.debut,
            endDate = rapport.fin,
            hikesHeld = rapport.nbRandonnees,
            participants = rapport.nbParticipants,
            hikesCancelled = rapport.nbAnnulees
        )
    }
}