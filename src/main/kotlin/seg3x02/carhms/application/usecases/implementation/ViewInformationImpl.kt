package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.responses.HikeDetailsDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.dtos.responses.HikerProfileDto
import seg3x02.carhms.application.dtos.responses.MyRegistrationDto
import seg3x02.carhms.application.dtos.responses.TrailDto
import seg3x02.carhms.application.usecases.ViewInformation
import seg3x02.carhms.domain.commun.RegleMetierException
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import seg3x02.carhms.domain.inscription.facade.InscriptionFacade
import seg3x02.carhms.domain.membre.entities.Randonneur
import seg3x02.carhms.domain.membre.facade.MembreFacade
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import seg3x02.carhms.domain.randonnee.facade.RandonneeFacade
import seg3x02.carhms.domain.sentier.facade.SentierFacade

// Lectures pour l'interface utilisateur (livrable 3). Passe seulement par les façades du domaine.
class ViewInformationImpl(
    private val randonneeFacade: RandonneeFacade,
    private val inscriptionFacade: InscriptionFacade,
    private val membreFacade: MembreFacade,
    private val sentierFacade: SentierFacade
) : ViewInformation {

    // Sentiers permis, triés par nom (formulaire « Créer une randonnée »)
    override fun listTrails(): List<TrailDto> =
        sentierFacade.sentiersPermis().sortedBy { it.nom }.map {
            TrailDto(it.id, it.nom, it.difficulte.difficulte, it.saison.libelle,
                it.pointDepart().latitude, it.pointDepart().longitude)
        }

    // Seules les randonnées ouvertes ou complètes sont visibles (H32)
    override fun hikeDetails(hikeId: String): HikeDetailsDto {
        val r = randonneeFacade.trouverRandonnee(hikeId)
        if (r.statut != StatutRandonnee.OUVERTE && r.statut != StatutRandonnee.COMPLETE)
            throw RegleMetierException("Cette randonnée n'est plus disponible.")
        return HikeDetailsDto(
            hikeId = r.id,
            title = r.titre,
            description = r.description,
            trailId = r.sentierId,
            trailName = nomSentier(r),
            startDateTime = r.debut,
            expectedDurationMinutes = r.dureeMinutes,
            registrationDeadline = r.dateLimite,
            capacity = r.capacite,
            remainingPlaces = inscriptionFacade.placesRestantes(r),
            difficulty = r.difficulte.difficulte,
            organizerName = membreFacade.trouverRandonneur(r.organisateurId)?.nom ?: "",
            status = r.statut.libelle
        )
    }

    override fun myRegistrations(hikerEmail: String): List<MyRegistrationDto> {
        val randonneur = obtenir(hikerEmail)
        return inscriptionFacade.inscriptionsActives(randonneur.id).map { i ->
            val r = randonneeFacade.trouverRandonnee(i.randonneeId)
            MyRegistrationDto(
                registrationId = i.id,
                hikeId = r.id,
                hikeTitle = r.titre,
                startDateTime = r.debut,
                status = i.statut.libelle,
                waitlistPosition = if (i.statut == StatutInscription.EN_ATTENTE) inscriptionFacade.position(i) else null,
                hikeStatus = r.statut.libelle
            )
        }.sortedBy { it.startDateTime }
    }

    override fun myOrganizedHikes(organizerEmail: String): List<HikeSummaryDto> {
        val organisateur = obtenir(organizerEmail)
        return randonneeFacade.randonneesDeLOrganisateur(organisateur.id).map { r ->
            HikeSummaryDto(
                hikeId = r.id,
                title = r.titre,
                trailName = nomSentier(r),
                startDateTime = r.debut,
                difficulty = r.difficulte.difficulte,
                organizerName = organisateur.nom,
                remainingPlaces = inscriptionFacade.placesRestantes(r),
                waitlistOnly = r.statut == StatutRandonnee.COMPLETE,
                status = r.statut.libelle
            )
        }
    }

    override fun myProfile(hikerEmail: String): HikerProfileDto {
        val r = obtenir(hikerEmail)
        return HikerProfileDto(
            email = r.courriel,
            fullName = r.nom,
            phone = r.telephone,
            address = r.adresse,
            emergencyContactName = r.contactUrgence.nom,
            emergencyContactPhone = r.contactUrgence.telephone,
            skillLevel = r.niveau.habilete,
            membershipStatus = r.adhesion.libelle,
            organizer = r.estOrganisateur(),
            organizerLevel = r.niveauOrganisateur?.difficulte,
            certificationExpiry = r.certification?.dateExpiration
        )
    }

    private fun obtenir(courriel: String): Randonneur =
        membreFacade.trouverParCourriel(courriel) ?: throw RegleMetierException("Randonneur inconnu.")

    private fun nomSentier(r: Randonnee): String = sentierFacade.trouverSentier(r.sentierId)?.nom ?: ""
}