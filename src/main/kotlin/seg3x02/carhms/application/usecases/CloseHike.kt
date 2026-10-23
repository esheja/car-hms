package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.CloseHikeDto
import seg3x02.carhms.application.dtos.queries.CompleteHikeDto

interface CloseHike {
    /** Ferme la randonnée (auteur « Système ») et annule les inscriptions en attente (H26). */
    fun closeHike(command: CloseHikeDto)

    /** Fait passer une randonnée fermée à « terminée » une fois sa date passée (H4). */
    fun completeHike(command: CompleteHikeDto)
}
