package seg3x02.carhms.application.dtos.queries

import java.time.LocalDate

data class RegisterHikerDto(
    val invitationCode: String,
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val address: String,
    val birthDate: LocalDate,
    val emergencyContact: EmergencyContactDto,
    /** débutant, intermédiaire, avancé, expert */
    val skillLevel: String,
    val waiverAccepted: Boolean,
    /** Obligatoire si le randonneur a moins de 18 ans (H14). */
    val legalGuardianName: String? = null
)
