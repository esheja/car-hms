package seg3x02.carhms.domain.commun

/**
 * Une seule échelle pour le niveau d'habileté, le niveau d'organisateur et la difficulté (H1, D1).
 * L'ordre des valeurs compte : FACILE < MODERE < DIFFICILE < TRES_DIFFICILE.
 */
enum class Niveau(val habilete: String, val difficulte: String) {
    FACILE("débutant", "facile"),
    MODERE("intermédiaire", "modéré"),
    DIFFICILE("avancé", "difficile"),
    TRES_DIFFICILE("expert", "très difficile");

    // Règle « un niveau au-dessus » (H2) : on accepte une randonnée plus facile,
    // du même niveau, ou d'un seul niveau plus difficile.
    fun peutFaire(difficulte: Niveau): Boolean = difficulte.ordinal <= this.ordinal + 1

    companion object {
        // Accepte les mots des deux échelles : "intermédiaire" et "modéré" donnent MODERE.
        fun depuisTexte(texte: String): Niveau =
            entries.firstOrNull { it.habilete == texte || it.difficulte == texte }
                ?: throw RegleMetierException("Niveau inconnu : $texte")
    }
}
