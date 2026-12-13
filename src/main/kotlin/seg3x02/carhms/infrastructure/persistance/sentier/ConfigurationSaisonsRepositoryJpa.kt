package seg3x02.carhms.infrastructure.persistance.sentier

import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.sentier.entities.ConfigurationSaisons
import seg3x02.carhms.domain.sentier.entities.PeriodeSaison
import seg3x02.carhms.domain.sentier.repositories.ConfigurationSaisonsRepository

// Il n'y a qu'une configuration : on la reconstruit à partir des périodes dans la table.
@Repository
class ConfigurationSaisonsRepositoryJpa(private val jpa: PeriodeSaisonJpaRepository) : ConfigurationSaisonsRepository {

    override fun obtenir(): ConfigurationSaisons {
        val config = ConfigurationSaisons()
        for (p in jpa.findAll()) config.modifierPeriode(PeriodeSaison(p.saison, p.debut, p.fin))
        return config
    }

    override fun sauvegarder(configuration: ConfigurationSaisons) {
        jpa.saveAll(configuration.toutesLesPeriodes.map { PeriodeSaisonJpa(it.saison, it.debut, it.fin) })
    }
}