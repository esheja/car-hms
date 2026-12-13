package seg3x02.carhms.infrastructure.persistance.notification

import jakarta.persistence.*
import seg3x02.carhms.domain.notification.entities.StatutEnvoi

// Table des courriels envoyés ou à renvoyer.
@Entity
@Table(name = "notifications")
class NotificationJpa(
    @Id
    var id: String = "",
    var destinataire: String = "",
    var sujet: String = "",
    @Column(columnDefinition = "TEXT")
    var contenu: String = "",
    @Enumerated(EnumType.STRING)
    var statut: StatutEnvoi = StatutEnvoi.A_ENVOYER
)