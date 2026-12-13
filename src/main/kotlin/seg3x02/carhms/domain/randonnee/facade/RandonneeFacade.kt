package seg3x02.carhms.domain.randonnee.facade

import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.randonnee.entities.NouvelleRandonnee
import seg3x02.carhms.domain.randonnee.entities.Randonnee
import java.time.LocalDateTime


interface RandonneeFacade {
    // Vérifie les règles propres à la randonnée, la crée et retourne son id.
    fun creerRandonnee(infos: NouvelleRandonnee, difficulte: Niveau, auteur: String, maintenant: LocalDateTime): String
    fun trouverRandonnee(id: String): Randonnee
    // Randonnées ouvertes et complètes, triées par date (H32).
    fun randonneesVisibles(): List<Randonnee>
    // Les randonnées dirigées par cet organisateur, triées par date (pour « Mes randonnées »).
    fun randonneesDeLOrganisateur(organisateurId: String): List<Randonnee>
    fun marquerComplete(id: String, auteur: String, maintenant: LocalDateTime)
    fun rouvrir(id: String, auteur: String, maintenant: LocalDateTime)
    fun fermerRandonnee(id: String, maintenant: LocalDateTime)
    fun terminerRandonnee(id: String, maintenant: LocalDateTime)

    // acteurId est l'id du randonneur qui annule (null pour un administrateur).
    fun annulerRandonnee(id: String, acteurId: String?, estAdministrateur: Boolean, auteur: String, motif: String, maintenant: LocalDateTime)
    fun marquerRappelEnvoye(id: String, avecAvertissement: Boolean, maintenant: LocalDateTime)
}
