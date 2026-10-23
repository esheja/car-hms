package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.SignUpForHikeDto

interface SignUpForHike {
    /** Inscription confirmée s'il reste une place, sinon en liste d'attente (H32). Envoie un courriel. */
    fun signUpForHike(command: SignUpForHikeDto)
}
