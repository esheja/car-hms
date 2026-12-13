package seg3x02.carhms.domain.notification.entities

// Un courriel à envoyer. On le garde pour pouvoir réessayer si l'envoi échoue (H20, D9).
// statut peut être donné pour reconstruire une notification lue dans la base (livrable 3).
class Notification(
    val id: String,
    val destinataire: String,
    val sujet: String,
    val contenu: String,
    statut: StatutEnvoi = StatutEnvoi.A_ENVOYER
) {
    var statut: StatutEnvoi = statut; private set

    fun marquerEnvoyee() { statut = StatutEnvoi.ENVOYEE }

    fun marquerARenvoyer() { statut = StatutEnvoi.A_RENVOYER }
}