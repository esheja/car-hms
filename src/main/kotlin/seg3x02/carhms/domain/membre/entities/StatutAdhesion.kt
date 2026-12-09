package seg3x02.carhms.domain.membre.entities

enum class StatutAdhesion(val libelle: String) {
    ACTIVE("active"),
    EXPIREE("expirée"),
    SUSPENDUE("suspendue");

    companion object {
        fun depuisTexte(texte: String): StatutAdhesion = entries.first { it.libelle == texte }
    }
}
