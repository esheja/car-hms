package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.responses.HikeDetailsDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto
import seg3x02.carhms.application.dtos.responses.HikerProfileDto
import seg3x02.carhms.application.dtos.responses.MyRegistrationDto
import seg3x02.carhms.application.dtos.responses.TrailDto

/** Lectures dont l'interface utilisateur a besoin. Lecture seulement : rien n'est modifié. */
interface ViewInformation {
    fun listTrails(): List<TrailDto>
    fun hikeDetails(hikeId: String): HikeDetailsDto
    fun myRegistrations(hikerEmail: String): List<MyRegistrationDto>
    fun myOrganizedHikes(organizerEmail: String): List<HikeSummaryDto>
    fun myProfile(hikerEmail: String): HikerProfileDto
}