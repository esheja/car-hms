package seg3x02.carhms.infrastructure.persistance.inscription

import jakarta.persistence.*
import seg3x02.carhms.domain.inscription.entities.StatutInscription
import java.time.LocalDateTime

// Table des inscriptions. On garde seulement les ids de la randonnée et du randonneur (D2).
@Entity
@Table(name = "inscriptions")
class InscriptionJpa(
    @Id
    var id: String = "",
    var randonneeId: String = "",
    var randonneurId: String = "",
    @Enumerated(EnumType.STRING)
    var statut: StatutInscription = StatutInscription.CONFIRMEE,
    var dateInscription: LocalDateTime = LocalDateTime.now(),
    var dateAnnulation: LocalDateTime? = null
)