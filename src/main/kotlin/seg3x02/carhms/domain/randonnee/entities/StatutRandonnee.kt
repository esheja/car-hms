package seg3x02.carhms.domain.randonnee.entities

// Les cinq statuts d'une randonnée (H4).
enum class StatutRandonnee(val libelle: String) {
    OUVERTE("ouverte"),
    COMPLETE("complète"),
    FERMEE("fermée"),
    TERMINEE("terminée"),
    ANNULEE("annulée");

    companion object {
        fun depuisTexte(texte: String): StatutRandonnee = entries.first { it.libelle == texte }
    }
}
