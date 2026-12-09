package seg3x02.carhms.domain.membre.events

import seg3x02.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime
import java.util.UUID

// Émis quand un code d'invitation est utilisé.
data class CodeInvitationUtilise(
    val code: String,
    val randonneurId: String,
    override val date: LocalDateTime,
    override val id: UUID = UUID.randomUUID()
) : EvenementDomaine
