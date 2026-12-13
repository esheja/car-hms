package seg3x02.carhms.infrastructure.persistance.identite

import jakarta.persistence.*
import seg3x02.carhms.domain.identite.entities.Role

// Table des comptes de connexion. Le mot de passe est gardé haché.
@Entity
@Table(name = "comptes")
class CompteJpa(
    @Id
    var id: String = "",
    @Column(unique = true)
    var courriel: String = "",
    var motDePasseHache: String = "",
    @Enumerated(EnumType.STRING)
    var role: Role = Role.RANDONNEUR
)