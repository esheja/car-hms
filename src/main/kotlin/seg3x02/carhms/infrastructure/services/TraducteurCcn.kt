package seg3x02.carhms.infrastructure.services

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.stereotype.Component
import seg3x02.carhms.domain.commun.Niveau
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import seg3x02.carhms.domain.sentier.entities.Saison

/**
 * Couche anticorruption : traduit le GeoJSON de la CCN dans le vocabulaire de notre domaine.
 * La CCN donne un sentier en plusieurs segments : on regroupe les segments par nom de sentier.
 */
@Component
class TraducteurCcn {

    fun traduire(geojson: JsonNode): List<DonneesSentier> {
        val segments = geojson["features"] ?: throw IllegalStateException("Réponse de la CCN sans « features »")

        return segments
            // On ignore les segments sans vrai nom (vide ou « N/A »)
            .filter {
                val nom = it["properties"]["TRAIL_NAME"].asText("").trim()
                nom.isNotBlank() && !nom.equals("N/A", ignoreCase = true)
            }
            .groupBy { it["properties"]["TRAIL_NAME"].asText().trim() }
            .map { (nom, morceaux) ->
                val proprietes = morceaux.first()["properties"]
                DonneesSentier(
                    id = "ccn-" + nom.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-'),
                    nom = nom,
                    difficulte = difficulte(proprietes["DIFFICULTY"].asText("")),
                    saison = saison(proprietes["SEASON"].asText("")),
                    randonneePermise = morceaux.any { it["properties"]["HIKING"].asText("") == "Y" },
                    trace = morceaux.flatMap { points(it["geometry"]?.get("coordinates")) }
                )
            }
            .filter { it.trace.isNotEmpty() }   // il faut au moins un point de départ (H18)
    }

    // "Easy / Facile" -> FACILE, etc. Inconnu -> MODERE (voir les hypothèses).
    private fun difficulte(texte: String): Niveau {
        val t = texte.lowercase()
        return when {
            "very" in t || "très" in t -> Niveau.TRES_DIFFICILE
            "difficult" in t -> Niveau.DIFFICILE
            "intermediate" in t || "intermédiaire" in t || "moderate" in t -> Niveau.MODERE
            "easy" in t || "facile" in t -> Niveau.FACILE
            else -> Niveau.MODERE
        }
    }

    // "Year-Round" -> TOUTE_ANNEE, "Summer" -> ETE, "Winter" -> HIVER. Inconnu -> TOUTE_ANNEE.
    private fun saison(texte: String): Saison {
        val t = texte.lowercase()
        return when {
            "summer" in t || "été" in t -> Saison.ETE
            "winter" in t || "hiver" in t -> Saison.HIVER
            else -> Saison.TOUTE_ANNEE
        }
    }

    // Les coordonnées GeoJSON sont [longitude, latitude]. Marche pour LineString et MultiLineString.
    private fun points(noeud: JsonNode?): List<Coordonnee> {
        if (noeud == null || !noeud.isArray || noeud.size() == 0) return emptyList()
        if (noeud[0].isNumber) return listOf(Coordonnee(latitude = noeud[1].asDouble(), longitude = noeud[0].asDouble()))
        return noeud.flatMap { points(it) }
    }
}