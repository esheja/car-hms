package seg3x02.carhms.domain.sentier.entities

import seg3x02.carhms.domain.commun.Niveau

/**
 * Racine de l'agrégat Sentier : copie locale d'un sentier de la CCN (H17).
 * Les valeurs peuvent changer quand on relit les données de la CCN.
 */
class Sentier(
    val id: String,
    nom: String,
    difficulte: Niveau,
    saison: Saison,
    randonneePermise: Boolean,
    trace: List<Coordonnee>
) {
    var nom = nom; private set
    var difficulte = difficulte; private set
    var saison = saison; private set
    var randonneePermise = randonneePermise; private set
    var trace = trace; private set

    // Le point de départ est le premier point du tracé (H18).
    fun pointDepart(): Coordonnee = trace.first()

    // Met à jour la copie locale avec les nouvelles données de la CCN.
    fun mettreAJour(donnees: DonneesSentier) {
        nom = donnees.nom
        difficulte = donnees.difficulte
        saison = donnees.saison
        randonneePermise = donnees.randonneePermise
        trace = donnees.trace
    }
}
