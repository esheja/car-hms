package seg3x02.carhms.infrastructure.services

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3x02.carhms.application.services.ServiceMeteo
import seg3x02.carhms.domain.meteo.entities.PrevisionMeteo
import seg3x02.carhms.domain.sentier.entities.Coordonnee
import java.time.LocalDate

// Prévisions météo avec Open-Meteo (gratuit, sans clé).
// Si le service ne répond pas (ou l'adresse est invalide), une exception est lancée :
// SendHikeReminderImpl envoie alors le rappel sans avertissement météo.
@Component
class ServiceMeteoOpenMeteo(@Value("\${meteo.url}") url: String) : ServiceMeteo {

    // Délai court : on ne veut pas bloquer l'envoi du rappel si le service est lent
    private val client: RestClient = RestClient.builder()
        .baseUrl(url)
        .requestFactory(SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(3000)
            setReadTimeout(3000)
        })
        .build()

    override fun prevision(lieu: Coordonnee, date: LocalDate): PrevisionMeteo {
        val reponse = client.get()
            .uri {
                it.queryParam("latitude", lieu.latitude)
                    .queryParam("longitude", lieu.longitude)
                    .queryParam("daily", "rain_sum,snowfall_sum")
                    .queryParam("timezone", "America/Toronto")
                    .queryParam("start_date", date)
                    .queryParam("end_date", date)
                    .build()
            }
            .retrieve()
            .body(JsonNode::class.java)
            ?: throw IllegalStateException("Réponse vide du service météo")

        // Exemple de réponse : {"daily": {"rain_sum": [2.4], "snowfall_sum": [0.0]}}
        val jour = reponse["daily"]
        val pluie = jour["rain_sum"][0].asDouble() > 0.0
        val neige = jour["snowfall_sum"][0].asDouble() > 0.0
        return PrevisionMeteo(date, pluie, neige)
    }
}