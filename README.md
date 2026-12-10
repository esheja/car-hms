# CAR-HMS : Système de gestion des événements de randonnée du Cairn (Groupe 7)

Livrable 1 (SEG 3502) : structure du domaine, interfaces des cas d'utilisation, DTO de requête et contrats Cucumber.

Livrable 2 (SEG 3502) : modèle du domaine, réalisations des cas d'utilisation et contrats exécutables. Document : [`docs/livrable2.md`](docs/livrable2.md).

- `domain/` : un sous-paquetage par sous-domaine (voir le README de chacun).
- `application/usecases/` : une interface par cas d'utilisation (sauf Sign In, Sign Out, Generate Trail Usage Report).
- `application/dtos/queries/` : DTO de requête des commandes d'application.
- `application/dtos/responses/` : DTO de réponse (lecture seule).
- `src/test/resources/seg3x02/carhms/contracts/` : un fichier `.feature` (en français) par commande d'application.
- `application/services/` : interfaces des services externes (courriel, météo, CCN, horloge, événements).
- `application/usecases/implementation/` : réalisations des cas d'utilisation (livrable 2).
- `src/test/kotlin/seg3x02/carhms/contracts/` : définitions d'étapes et stubs. Lancer les contrats : `./gradlew test`.
- `.github/workflows/contrats.yml` : workflow (déclenché à la main) qui exécute les contrats.
