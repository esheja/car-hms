package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.UpdateHikerAsAdminDto
import seg3x02.carhms.application.dtos.queries.UpdateOwnProfileDto

interface UpdateHiker {
    /** Le randonneur modifie son propre profil, sans pouvoir toucher à son niveau (H24). */
    fun updateOwnProfile(command: UpdateOwnProfileDto)

    /** L'administrateur modifie adhésion, niveau, certification et niveau d'organisateur. */
    fun updateHikerAsAdmin(command: UpdateHikerAsAdminDto)
}
