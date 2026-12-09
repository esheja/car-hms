package seg3x02.carhms.domain.membre.repositories

import seg3x02.carhms.domain.membre.entities.CodeInvitation

// Les codes sont entrés par les administrateurs (H13).
interface CodeInvitationRepository {
    fun sauvegarder(code: CodeInvitation): CodeInvitation
    fun trouver(code: String): CodeInvitation?
}
