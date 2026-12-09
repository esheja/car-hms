package seg3x02.carhms.domain.inscription.entities

enum class StatutInscription(val libelle: String) {
    CONFIRMEE("confirmée"),
    EN_ATTENTE("en liste d'attente"),
    ANNULEE("annulée")
}
