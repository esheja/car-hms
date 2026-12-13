package seg3x02.carhms.infrastructure.persistance.randonnee

import jakarta.persistence.*
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.randonnee.entities.StatutRandonnee
import java.time.LocalDateTime

// Une ligne de l'historique des statuts, gardée dans une table à part.
@Embeddable
class ChangementStatutJpa(
    @Enumerated(EnumType.STRING)
    var statut: StatutRandonnee = StatutRandonnee.OUVERTE,
    var auteur: String = "",
    var date: LocalDateTime = LocalDateTime.now(),
    var motif: String? = null
)

// Table des randonnées.
@Entity
@Table(name = "randonnees")
class RandonneeJpa(
    @Id
    var id: String = "",
    var titre: String = "",
    @Column(columnDefinition = "TEXT")
    var description: String = "",
    var sentierId: String = "",
    var organisateurId: String = "",
    var debut: LocalDateTime = LocalDateTime.now(),
    var dureeMinutes: Int = 0,
    var dateLimite: LocalDateTime = LocalDateTime.now(),
    var capacite: Int = 0,
    @Enumerated(EnumType.STRING)
    var difficulte: Niveau = Niveau.FACILE,
    @Enumerated(EnumType.STRING)
    var statut: StatutRandonnee = StatutRandonnee.OUVERTE,
    var rappelEnvoye: Boolean = false,
    var motifAnnulation: String? = null,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "randonnee_historique", joinColumns = [JoinColumn(name = "randonnee_id")])
    @OrderColumn(name = "ordre")
    var historique: MutableList<ChangementStatutJpa> = mutableListOf()
)