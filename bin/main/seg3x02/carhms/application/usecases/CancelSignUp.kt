package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.CancelSignUpDto

interface CancelSignUp {
    /** Annule l'inscription ; promeut le premier en attente ou rouvre la randonnée (H6). */
    fun cancelSignUp(command: CancelSignUpDto)
}
