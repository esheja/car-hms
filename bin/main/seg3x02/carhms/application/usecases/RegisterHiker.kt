package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.RegisterHikerDto

interface RegisterHiker {
    /** Crée un randonneur avec une adhésion active et marque le code d'invitation comme utilisé (H13). */
    fun registerHiker(command: RegisterHikerDto)
}
