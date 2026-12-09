package seg3x02.carhms.domain.notification.entities

// Un courriel à envoyer. On le garde pour pouvoir réessayer si l'envoi échoue (H20, D9).
class Notification(
    val id: String,
    val destinataire: String,
    val sujet: String,
    val contenu: String
) {
    var statut: StatutEnvoi = StatutEnvoi.A_ENVOYER; private set

    fun marquerEnvoyee() { statut = StatutEnvoi.ENVOYEE }

    fun marquerARenvoyer() { statut = StatutEnvoi.A_RENVOYER }
}
