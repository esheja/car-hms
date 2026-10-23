package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.SendHikeReminderDto

interface SendHikeReminder {
    /** Envoie le rappel aux inscrits confirmés, avec avertissement météo si pluie ou neige (H21). */
    fun sendHikeReminder(command: SendHikeReminderDto)
}
