package seg3x02.carhms.infrastructure.persistance.membre

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "codes_invitation")
class CodeInvitationJpa(
    @Id
    var code: String = "",
    var utilise: Boolean = false,
    var randonneurId: String? = null
)