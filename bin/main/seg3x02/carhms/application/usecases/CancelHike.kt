package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.CancelHikeDto

interface CancelHike {
    /** Annule la randonnée et toutes ses inscriptions, avec motif obligatoire (H10). */
    fun cancelHike(command: CancelHikeDto)
}
