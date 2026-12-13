package seg3x02.carhms.infrastructure.persistance.membre

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.membre.entities.CodeInvitation
import seg3x02.carhms.domain.membre.repositories.CodeInvitationRepository

// Adaptateur : réalise le dépôt des codes d'invitation avec la base de données.
@Repository
class CodeInvitationRepositoryJpa(private val jpa: CodeInvitationJpaRepository) : CodeInvitationRepository {

    override fun sauvegarder(code: CodeInvitation): CodeInvitation {
        jpa.save(CodeInvitationJpa(code.code, code.utilise, code.randonneurId))
        return code
    }

    override fun trouver(code: String): CodeInvitation? =
        jpa.findById(code).orElse(null)?.let { CodeInvitation(it.code, it.utilise, it.randonneurId) }
}