package seg3x02.carhms.infrastructure.services

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3x02.carhms.application.services.ServiceCcn
import seg3x02.carhms.domain.sentier.entities.DonneesSentier
import java.net.URI

// Récupère les sentiers publiés par la CCN (service ArcGIS, format GeoJSON).
// Si la CCN ne répond pas, une exception est lancée : CreateHikeImpl garde alors
// la copie locale des sentiers (H17).
@Component
class ServiceCcnArcGis(
    @Value("\${ccn.url}") private val url: String,
    private val traducteur: TraducteurCcn
) : ServiceCcn {

    // La réponse peut être grosse : on laisse un peu plus de temps que pour la météo
    private val client: RestClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(5000)
            setReadTimeout(10000)
        })
        .build()

    override fun recupererSentiers(): List<DonneesSentier> {
        val geojson = client.get()
            .uri(URI.create(url))   // l'adresse est déjà complète (avec la requête)
            .retrieve()
            .body(JsonNode::class.java)
            ?: throw IllegalStateException("Réponse vide de la CCN")
        return traducteur.traduire(geojson)
    }
}