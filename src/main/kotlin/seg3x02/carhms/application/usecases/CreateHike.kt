package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.CreateHikeDto

interface CreateHike {
    /** Crée une randonnée ouverte et retourne son identifiant unique. */
    fun createHike(command: CreateHikeDto): String
}
