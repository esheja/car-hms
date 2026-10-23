# CAR-HMS : Système de gestion des événements de randonnée du Cairn (Groupe 7)

Livrable 1 (SEG 3102/3502) : structure du domaine, interfaces des cas d'utilisation, DTO de requête et contrats Cucumber.

- `domain/` : un sous-paquetage par sous-domaine (voir le README de chacun).
- `application/usecases/` : une interface par cas d'utilisation (sauf Sign In, Sign Out, Generate Trail Usage Report).
- `application/dtos/queries/` : DTO de requête des commandes d'application.
- `application/dtos/responses/` : DTO de réponse (lecture seule).
- `src/test/resources/seg3x02/carhms/contracts/` : un fichier `.feature` (en français) par commande d'application.
