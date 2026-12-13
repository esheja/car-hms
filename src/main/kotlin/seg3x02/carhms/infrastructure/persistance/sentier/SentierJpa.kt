package seg3x02.carhms.infrastructure.persistance.sentier

import jakarta.persistence.*
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.sentier.entities.Saison

// Un point du tracé, gardé dans une table à part.
@Embeddable
class PointJpa(
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
)

// Table des sentiers. Classe séparée du domaine pour que le domaine ne dépende pas de JPA.
@Entity
@Table(name = "sentiers")
class SentierJpa(
    @Id
    var id: String = "",
    var nom: String = "",
    @Enumerated(EnumType.STRING)
    var difficulte: Niveau = Niveau.FACILE,
    @Enumerated(EnumType.STRING)
    var saison: Saison = Saison.TOUTE_ANNEE,
    var randonneePermise: Boolean = true,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sentier_trace", joinColumns = [JoinColumn(name = "sentier_id")])
    @OrderColumn(name = "ordre")
    var trace: MutableList<PointJpa> = mutableListOf()
)