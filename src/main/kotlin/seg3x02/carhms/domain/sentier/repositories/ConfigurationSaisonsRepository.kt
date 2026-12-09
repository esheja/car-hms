package seg3x02.carhms.domain.sentier.repositories

import seg3x02.carhms.domain.sentier.entities.ConfigurationSaisons

// Il n'y a qu'une seule configuration des saisons dans le système.
interface ConfigurationSaisonsRepository {
    fun obtenir(): ConfigurationSaisons
    fun sauvegarder(configuration: ConfigurationSaisons)
}
