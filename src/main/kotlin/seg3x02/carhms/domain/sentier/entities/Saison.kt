package seg3x02.carhms.domain.sentier.entities

// Saison donnée par la CCN (H19).
enum class Saison(val libelle: String) {
    TOUTE_ANNEE("toute l'année"),
    ETE("été"),
    HIVER("hiver");

    companion object {
        fun depuisTexte(texte: String): Saison = entries.first { it.libelle == texte }
    }
}
