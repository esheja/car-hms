# CAR-HMS : Système de gestion des événements de randonnée du Cairn (Groupe 7)

Livrable 1 (SEG 3502) : structure du domaine, interfaces des cas d'utilisation, DTO de requête et contrats Cucumber.

Livrable 2 (SEG 3502) : modèle du domaine, réalisations des cas d'utilisation et contrats exécutables. Document : [`docs/livrable2.md`](docs/livrable2.md).

Livrable 3 (SEG 3502) : infrastructure et système complet (persistance, sécurité, services externes, API Web, planificateur, frontend Angular, Docker). API : [`docs/api.md`](docs/api.md).

## Lancer l'application

Il faut seulement Docker Desktop. À la racine du dépôt :

```
docker compose up --build
```

La première fois, la construction prend quelques minutes. Ensuite :

| Service | Adresse |
|---|---|
| **Application (frontend Angular)** | **http://localhost:4200** |
| Backend (API) | http://localhost:8080/api/randonnees |
| Boîte de réception des courriels (Mailpit) | http://localhost:8025 |

Pour tout arrêter : `Ctrl+C`, puis `docker compose down`.
Pour repartir avec une base de données vide : `docker compose down -v`.

## Comptes de test

Créés automatiquement au premier démarrage.

| Rôle | Courriel | Mot de passe |
|---|---|---|
| Administrateur | `admin@cairn.ca` | `Admin123!` |
| Organisateur (certifié, niveau très difficile) | `org@cairn.ca` | `Org123!` |
| Randonneur (niveau intermédiaire) | `randonneur@cairn.ca` | `Rando123!` |

Codes d'invitation libres pour enregistrer un nouveau randonneur : `INVITE-001`, `INVITE-002`, `INVITE-003`, `INVITE-004`, `INVITE-005`.
Chaque code ne sert qu'une seule fois.

## Sentiers (CCN)

Au démarrage, l'application lit les sentiers de randonnée du parc de la Gatineau publiés par la CCN
(service ArcGIS *NCC Paths and Trails*). Si la CCN ne répond pas et qu'il n'y a encore aucun sentier,
une réplique des données de la CCN est chargée (`src/main/resources/ccn/sentiers.geojson`).

Saisons configurées : hiver du 1er décembre 2026 au 31 mars 2027, été du 1er mai au 31 octobre 2027.

## Planificateur : Fermer une randonnée et Envoyer le rappel

Le planificateur s'exécute chaque minute. Il :

- ferme les randonnées dont la date limite d'inscription est passée ;
- envoie le rappel (avec avertissement météo s'il y a de la pluie ou de la neige) aux randonnées qui commencent dans 24 heures ou moins ;
- passe à « terminée » les randonnées finies.

### Le déclencher sans attendre une vraie échéance

Les règles du domaine vérifient les dates (on ne peut pas fermer une randonnée avant sa date limite).
Pour les tests et la démo, l'administrateur peut donc **avancer l'heure de l'application**, puis lancer le planificateur.
Ces actions sont aussi disponibles avec des boutons dans la page d'administration du frontend.

```
# 1. Se connecter comme administrateur
curl -s -c admin.txt -H "Content-Type: application/json" -d '{"courriel":"admin@cairn.ca","motDePasse":"Admin123!"}' http://localhost:8080/api/auth/login

# 2. Avancer l'heure (ex. après la date limite et moins de 24 h avant le début)
curl -s -b admin.txt -X POST "http://localhost:8080/api/admin/horloge/avancer?heures=136"

# 3. Lancer le planificateur tout de suite
curl -s -b admin.txt -X POST http://localhost:8080/api/admin/planificateur/executer
# -> {"fermees":1,"rappels":1,"terminees":0}

# 4. Revenir à l'heure réelle
curl -s -b admin.txt -X POST http://localhost:8080/api/admin/horloge/reinitialiser
```

Le décalage de l'horloge revient à zéro quand l'application redémarre.

## Service météo indisponible

Pour montrer que le rappel est quand même envoyé sans avertissement météo, décommenter cette ligne dans
`docker-compose.yml` (service `backend`) puis relancer `docker compose up --build` :

```yaml
      METEO_URL: http://adresse-invalide
```

## Développement sans Docker (backend)

```
docker run -d --name carhms-db -e POSTGRES_DB=carhms -e POSTGRES_USER=carhms -e POSTGRES_PASSWORD=carhms -p 55432:5432 postgres:16
docker run -d --name carhms-mail -p 1025:1025 -p 8025:8025 axllent/mailpit
./gradlew bootRun
```

## Développement sans Docker (frontend)

Il faut Node.js 22.22 ou plus récent. Le backend doit tourner sur le port 8080.

```
cd frontend
npm install
npx ng serve
```

L'application est sur http://localhost:4200. Le fichier `proxy.conf.json` envoie les appels `/api` au backend.

## Contrats

```
./gradlew test
```

Les contrats utilisent toujours les stubs du livrable 2 (`src/test/kotlin/seg3x02/carhms/contracts/stubs/`) ;
ils n'ont pas besoin de la base de données.

## Structure du code

- `domain/` : un sous-paquetage par sous-domaine (voir le README de chacun).
- `application/usecases/` : une interface par cas d'utilisation, et leurs réalisations dans `implementation/`.
- `application/dtos/` : DTO de requête (`queries/`) et de réponse (`responses/`).
- `application/services/` : interfaces des services externes (courriel, météo, CCN, horloge).
- `infrastructure/persistance/` : entités JPA et adaptateurs qui réalisent les dépôts du domaine (PostgreSQL).
- `infrastructure/fabriques/` : réalisations des fabriques du domaine.
- `infrastructure/services/` : courriel (SMTP), météo (Open-Meteo), CCN (ArcGIS), horloge, événements.
- `infrastructure/securite/` : Spring Security, hachage des mots de passe (BCrypt).
- `infrastructure/web/` : contrôleurs REST (ils appellent seulement les cas d'utilisation).
- `infrastructure/planificateur/` : tâches planifiées.
- `infrastructure/config/` : assemblage des couches (injection des dépendances) et données de test.
- `frontend/` : application Angular (une page par fichier dans `src/app/pages/`), servie par nginx dans Docker.
- `src/test/resources/seg3x02/carhms/contracts/` : un fichier `.feature` (en français) par commande d'application.
- `.github/workflows/contrats.yml` : workflow (déclenché à la main) qui exécute les contrats.
