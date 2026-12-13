package seg3x02.carhms.infrastructure.persistance.membre

import jakarta.persistence.*
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.membre.entities.StatutAdhesion
import java.time.LocalDate

// Table des randonneurs. Les objets-valeurs (contact d'urgence, décharge, certification)
// sont mis à plat en colonnes dans la même table.
@Entity
@Table(name = "randonneurs")
class RandonneurJpa(
    @Id
    var id: String = "",
    var compteId: String = "",
    @Column(unique = true)
    var courriel: String = "",
    var nom: String = "",
    var telephone: String = "",
    var adresse: String = "",
    var dateNaissance: LocalDate = LocalDate.now(),

    // Contact d'urgence
    var contactNom: String = "",
    var contactTelephone: String = "",

    // Décharge
    var dechargeDate: LocalDate = LocalDate.now(),
    var dechargeTuteur: String? = null,

    @Enumerated(EnumType.STRING)
    var niveau: Niveau = Niveau.FACILE,
    var codeInvitation: String = "",
    @Enumerated(EnumType.STRING)
    var adhesion: StatutAdhesion = StatutAdhesion.ACTIVE,

    // Certification (null si le randonneur n'est pas organisateur)
    var certificationNumero: String? = null,
    var certificationDelivrance: LocalDate? = null,
    var certificationExpiration: LocalDate? = null,
    @Enumerated(EnumType.STRING)
    var niveauOrganisateur: Niveau? = null
)