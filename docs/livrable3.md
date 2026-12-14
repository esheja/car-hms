<div align="center">

## 1. Page couverture

# [Groupe 7]

## Système de gestion des événements de randonnée du Cairn
## CAR-HMS

### Livrable 3 : Infrastructure et système complet

**Cours :** SEG3502
**Professeur :** Kalonji Kalala
**Date :** 13 décembre 2026

| Membre de l'équipe | Numéro d'étudiant | Utilisateur GitHub |
|---|---|---|
| Marieva Ingabire | 300376249 | linga54 |
| Elssy Sheja | 300364336 | esheja |

Dépôt : https://github.com/esheja/car-hms

</div>

---

## 2. Sommaire exécutif

Ce document est notre troisième livrable pour le projet CAR-HMS. Dans les livrables 1 et 2, nous avions
analysé le domaine, puis codé les couches domaine et application. Ici, nous ajoutons l'infrastructure qui
rend le système complet : persistance avec PostgreSQL, sécurité avec Spring Security, services externes
(CCN, météo, courriel), API Web, planificateur et frontend Angular, le tout lancé avec Docker Compose.
Le document s'adresse au professeur et aux assistants du cours.

En résumé, nous présentons les hypothèses ajoutées et les changements faits aux couches domaine et
application, la justification de notre architecture (attributs de qualité, concurrence et déploiement),
la conception de l'interface utilisateur, notre déclaration sur l'IA générative et le lien vers la vidéo
de démonstration. Les 109 scénarios des contrats Cucumber réussissent toujours (`./gradlew test`).

## 3. Description de l'équipe et des rôles

À COMPLÉTER : noms, pourcentages et heures.

| Membre | Tâches réalisées | % du travail |
|---|---|---|
| À COMPLÉTER | Persistance : entités JPA et adaptateurs des 8 dépôts, fabriques | |
| À COMPLÉTER | Sécurité : BCrypt, connexion et déconnexion, règles d'accès | |
| À COMPLÉTER | Services externes : courriel (Mailpit), météo (Open-Meteo), CCN (ArcGIS + réplique) | |
| À COMPLÉTER | API Web (contrôleurs REST), rapport d'utilisation des sentiers, requêtes de lecture | |
| À COMPLÉTER | Planificateur et horloge de démonstration, Docker du backend, README | |
| À COMPLÉTER | Frontend Angular (toutes les pages), Docker du frontend | |
| À COMPLÉTER | Maquette filaire, storyboards, document, vidéo de démonstration | |

## 4. Hypothèses

Les hypothèses H1 à H32 du livrable 1 et les décisions D1 à D18 du livrable 2 sont toujours valides,
sauf D14 (voir I2). Voici les hypothèses et décisions ajoutées pour le livrable 3, et chaque modification
faite aux couches domaine et application, avec sa justification.

### 4.1 Modifications du domaine et de la couche application

**I1. Reconstruction des objets lus dans la base.** Certaines entités ne pouvaient pas être reconstruites
avec leur état réel, parce que des attributs commençaient toujours à la même valeur. Nous avons ajouté des
paramètres optionnels au constructeur (avec une valeur par défaut, donc le code existant et les contrats
ne changent pas) :
- `CodeInvitation` : `utilise`, `randonneurId`
- `Notification` : `statut`
- `Inscription` : `dateAnnulation`
- `Randonneur` : `certification`, `niveauOrganisateur`
- `Randonnee` : `rappelEnvoye`, `motifAnnulation`, `historique`

Nous avons aussi ajouté la propriété en lecture seule `toutesLesPeriodes` à `ConfigurationSaisons` pour
pouvoir sauvegarder les périodes. Les règles du domaine n'ont pas changé.

**I2. `EmetteurEvenements` déplacé dans le domaine (remplace D14).** Au livrable 2, l'interface était dans
`application.services`, mais trois façades du domaine l'utilisaient. Le domaine dépendait donc de la couche
application, ce qui va contre l'architecture propre. Elle est maintenant dans `domain.commun`.
L'implémentation (`EmetteurEvenementsSpring`) est dans l'infrastructure.

**I3. Hachage des mots de passe hors du domaine.** Au livrable 2, `Compte` hachait lui-même le mot de passe
avec SHA-256 sans sel. Ce n'est pas un stockage sûr, et le choix de l'algorithme est un détail technique.
Nous avons ajouté l'interface de domaine `HacheurMotDePasse` (`domain.identite.services`), utilisée par
`IdentiteFacadeImpl`. L'infrastructure la réalise avec BCrypt (`HacheurBCrypt`) et les contrats avec un stub.
`Compte` reçoit maintenant un mot de passe déjà haché, et `CompteFactory.creerCompte` reçoit le hachage.

**I4. Deux méthodes de lecture dans les façades.** `InscriptionFacade.inscriptionsActives` et
`RandonneeFacade.randonneesDeLOrganisateur` donnent les inscriptions d'un randonneur et les randonnées
d'un organisateur. L'interface en a besoin pour « Mes inscriptions » (il faut l'identifiant pour annuler)
et « Mes randonnées ».

**I5. Nouveau cas d'utilisation : Générer un rapport d'utilisation des sentiers.** `GenerateTrailUsageReport`
(interface, DTO et réalisation). Seul un administrateur peut l'utiliser. Le calcul reste dans `RapportFacade`.

**I6. Nouveau cas d'utilisation de lecture : `ViewInformation`.** Il regroupe les lectures dont l'interface
a besoin : liste des sentiers, détails d'une randonnée, mes inscriptions, mes randonnées et mon profil.
Il passe seulement par les façades et ne modifie rien.

**I7. Connexion et déconnexion.** Ces cas d'utilisation sont réalisés par Spring Security dans
l'infrastructure (`AuthController`, `ServiceUtilisateurs`). Ils lisent les comptes avec le dépôt du domaine
`CompteRepository`. Ils ne changent aucune règle du domaine, donc nous n'avons pas ajouté de cas
d'utilisation dans la couche application.

### 4.2 Hypothèses de l'infrastructure

**I8. Session côté serveur.** Après la connexion, l'utilisateur est gardé dans une session HTTP
(cookie `JSESSIONID`, `HttpOnly`). Le frontend et le backend sont servis à la même adresse (nginx
redirige `/api` vers le backend), donc la protection CSRF de Spring est désactivée.

**I9. Le courriel vient toujours de la session.** Les DTO contiennent des courriels (`organizerEmail`,
`hikerEmail`, `actorEmail`...). Les contrôleurs les remplissent toujours avec l'utilisateur connecté, jamais
avec le corps de la requête, pour qu'on ne puisse pas agir à la place de quelqu'un d'autre.

**I10. Données de la CCN.** Nous utilisons le service ArcGIS de la CCN (*NCC Paths and Trails*), filtré
sur les segments du parc de la Gatineau où la randonnée est permise. La CCN donne un sentier en plusieurs
segments : nous les regroupons par nom (`TraducteurCcn`). Les segments sans nom (« N/A ») sont ignorés.
Une difficulté inconnue devient `MODERE` et une saison inconnue devient `TOUTE_ANNEE`. Une réplique des
données de la CCN est gardée dans `src/main/resources/ccn/sentiers.geojson`.

**I11. Saisons.** Au premier démarrage, l'hiver est configuré du 1er décembre 2026 au 31 mars 2027 et
l'été du 1er mai au 31 octobre 2027.

**I12. Horloge de démonstration.** Les règles du domaine vérifient les dates (on ne peut pas fermer une
randonnée avant sa date limite). Pour déclencher le planificateur sans attendre, l'administrateur peut
avancer l'heure de l'application (`HorlogeSysteme`). Le décalage revient à zéro au redémarrage.

**I13. Fuseau horaire.** Toutes les heures sont celles d'Ottawa (`America/Toronto`), aussi dans Docker.

**I14. Transactions.** Les contrôleurs qui modifient des données sont `@Transactional` : si une règle échoue
au milieu d'un cas d'utilisation, rien n'est sauvegardé (comme D15).

## 5. Justification architecturale

### 5.1 Structure du code (architecture propre)

| Couche | Paquetage | Dépend de |
|---|---|---|
| Domaine | `domain` | rien (aucune annotation Spring ou JPA) |
| Application | `application` | domaine |
| Infrastructure | `infrastructure` | application et domaine |

- **Persistance** (`infrastructure.persistance`) : pour chaque dépôt du domaine, une entité JPA séparée,
  une interface Spring Data et un adaptateur qui réalise l'interface du domaine. Le domaine ne connaît pas JPA.
- **Fabriques** (`infrastructure.fabriques`) : réalisations des fabriques du domaine (nouvel UUID).
- **Services externes** (`infrastructure.services`) : réalisations des interfaces de `application.services`.
- **Web** (`infrastructure.web`) : les contrôleurs appellent seulement les cas d'utilisation, jamais les
  dépôts ni le domaine.
- **Assemblage** (`infrastructure.config.ConfigurationApplication`) : Spring crée les façades et les cas
  d'utilisation avec `@Bean` et leur injecte les dépôts, les fabriques et les services. Les dépendances sont
  donc inversées et injectées.

Les contrats du livrable 2 utilisent toujours les stubs (`src/test`) et réussissent sans base de données.

### 5.2 Attributs de qualité

**Authentification et autorisation.**
- Spring Security avec une session côté serveur. Les mots de passe sont hachés avec BCrypt (sel aléatoire).
- Règles d'accès (`ConfigurationSecurite`) : sans connexion, on peut seulement consulter les randonnées
  ouvertes, s'enregistrer et se connecter. `/api/admin/...` est réservé au rôle `ADMINISTRATEUR`. Tout le
  reste exige d'être connecté. Un accès non connecté donne 401, un accès sans le bon rôle donne 403.
- Les règles plus fines restent dans le domaine : être organisateur dépend de la certification (D7), et
  un organisateur ne peut annuler que ses propres randonnées (H10).
- L'utilisateur est toujours pris dans la session (I9).

**Confidentialité des informations des randonneurs.**
- Les réponses de « Parcourir » et des détails d'une randonnée donnent seulement le nom de l'organisateur,
  jamais ses coordonnées (H30).
- Le profil (adresse, téléphone, contact d'urgence) est lisible et modifiable seulement par le randonneur
  connecté (`/api/moi/profil`).
- Les mots de passe ne sont jamais renvoyés et sont gardés hachés.

**Indisponibilité des services externes.**
- Courriel : chaque courriel est d'abord enregistré comme `Notification`. Si le serveur SMTP ne répond pas
  (délai de 3 secondes), la notification est marquée « à renvoyer » et le cas d'utilisation continue (H20, D16).
- Météo : si Open-Meteo ne répond pas (délai de 3 secondes), le rappel est quand même envoyé, sans
  avertissement météo. L'adresse est configurable (`METEO_URL`) pour le montrer dans la démo.
- CCN : à la création d'une randonnée, si la CCN ne répond pas, on garde la copie locale des sentiers (H17).
  Si la CCN ne répond pas au premier démarrage, la réplique des données de la CCN est chargée (I10).
- Planificateur : si une randonnée échoue, les autres sont quand même traitées.

À COMPLÉTER : vérifier dans le document des exigences s'il y a d'autres attributs de qualité, et ajouter
le mécanisme qui les satisfait.

### 5.3 Concurrence et déploiement

**Style choisi : application monopage (client riche).** Le frontend Angular est téléchargé une fois par le
navigateur, puis il affiche les pages lui-même et appelle le backend avec une API REST (JSON). Nous l'avons
choisi parce que :
- les contraintes du cahier des charges demandent Angular avec TypeScript ;
- le backend n'a qu'un rôle : exposer les commandes de l'application. Il ne génère pas de HTML ;
- plusieurs utilisateurs peuvent utiliser le système en même temps : chaque requête est traitée dans son
  propre fil d'exécution par Tomcat, et la base de données gère les accès concurrents avec les transactions ;
- le planificateur s'exécute dans le backend, dans un fil séparé, chaque minute.

**Diagramme de déploiement (Docker Compose).**

```mermaid
flowchart LR
    N[Navigateur] -->|HTTP| F
    subgraph Docker Compose
        F[frontend<br/>nginx + Angular<br/>port 80, localhost:4200] -->|/api : HTTP REST| B[backend<br/>Spring Boot<br/>port 8080]
        B -->|JDBC port 5432| D[(db<br/>PostgreSQL 16)]
        B -->|SMTP port 1025| C[courriel<br/>Mailpit]
    end
    B -->|HTTPS| M[Open-Meteo]
    B -->|HTTPS| G[CCN ArcGIS]
    N -->|HTTP port 8025| C
```

- `frontend` : nginx sert les fichiers Angular et redirige `/api` vers `backend`. L'application est sur http://localhost:4200.
- `backend` : l'application Spring Boot (image construite avec le `Dockerfile`, en deux étapes).
- `db` : PostgreSQL 16. Les données sont gardées dans le volume `donnees-db`. Le backend attend que la base
  soit prête (`healthcheck`).
- `courriel` : Mailpit reçoit tous les courriels. On les lit sur http://localhost:8025.
- Open-Meteo et la CCN sont des services externes sur Internet.

## 6. Conception de l'expérience utilisateur

L'interface est une application Angular en français. Une barre de navigation en haut montre seulement
les liens permis pour le rôle de l'utilisateur (visiteur, randonneur, organisateur ou administrateur).
Chaque page a un titre, puis soit une liste (tableau), soit un formulaire. Les erreurs du backend
(règles du club) sont affichées telles quelles dans une zone rouge, et les confirmations dans une zone verte.

| Page | Adresse | Qui |
|---|---|---|
| Randonnées (parcourir) | `/` | tout le monde |
| Détails d'une randonnée et S'inscrire | `/randonnees/{id}` | tout le monde (s'inscrire : randonneur) |
| Connexion | `/connexion` | visiteur |
| S'enregistrer | `/enregistrement` | visiteur avec un code d'invitation |
| Mes inscriptions (annuler) | `/mes-inscriptions` | randonneur |
| Mon profil | `/profil` | randonneur |
| Créer une randonnée | `/creer` | organisateur |
| Mes randonnées (annuler) | `/mes-randonnees` | organisateur |
| Administration (randonneur, rapport, planificateur) | `/admin` | administrateur |

### 6.1 Maquette filaire

![Maquette filaire](images/maquette-filaire.png)

### 6.2 Storyboards

Les storyboards montrent la suite des vues de l'application pour chaque cas d'utilisation.

![Storyboard Connexion](images/storyboard-connexion.png)

![Storyboard Déconnexion](images/storyboard-deconnexion.png)

![Storyboard Créer une randonnée](images/storyboard-creer-randonnee.png)

![Storyboard S'inscrire à une randonnée](images/storyboard-inscription.png)

## 7. Déclaration relative à l'IA générative

À COMPLÉTER et vérifier par l'équipe.

- **Outil :** Claude (Anthropic), modèle Claude Opus 5.5, utilisé dans l'application claude.ai.
- **Parties du code concernées :** infrastructure du backend (persistance JPA, fabriques, sécurité,
  services externes, contrôleurs, planificateur, configuration, Docker), petites modifications du domaine
  décrites à la section 4.1, frontend Angular (pages, services, gardes, Docker et nginx), README,
  `docs/api.md`, maquette filaire et storyboards (captures d'écran de l'application).
- **Tâches effectuées :** proposer le plan de travail, écrire le code étape par étape, expliquer les
  erreurs de compilation et proposer des corrections.
- **Vérification :** chaque étape a été compilée et lancée dans IntelliJ. Nous avons vérifié les tables
  créées dans PostgreSQL (`psql`), testé chaque adresse de l'API avec `curl` (connexion, accès refusés
  401 et 403, création d'une randonnée, inscription, courriel reçu dans Mailpit, cycle complet
  fermeture–rappel–terminée avec l'horloge de démonstration, rapport) et exécuté les 109 contrats
  (`./gradlew test`) après chaque modification du domaine. Pour le frontend, nous avons compilé
  l'application (`ng build`), puis testé chaque page avec le backend lancé par Docker Compose
  (connexion, déconnexion, créer une randonnée, s'inscrire, annuler, profil, administration).

## 8. Démonstration

À COMPLÉTER : lien vers la vidéo de démonstration (environ 10 minutes).

## 9. Références

- K. Kalala, *Système de gestion des événements de randonnée du Cairn (CAR-HMS) – Document des exigences
  initiales*, CAR-Req-01, Université d'Ottawa, 2026.
- K. Kalala, *SEG 3502 – Projet de l'automne 2026, Livrable 3 : Infrastructure et système complet*,
  Université d'Ottawa, 2026.
- Groupe 7, *CAR-HMS – Livrables 1 et 2*, Université d'Ottawa, 2026.
- K. Kalala, exemple *auction-system-spring-mvc* :
  https://github.com/SEG3102-Fall2026/auction-system-spring-mvc
- Commission de la capitale nationale, *NCC Paths and Trails* (ArcGIS) :
  https://services2.arcgis.com/WLyMuW006nKOfa5Z/ArcGIS/rest/services/NCC_Paths_and_Trails/FeatureServer/1
- Open-Meteo, API de prévisions météo : https://open-meteo.com
- Documentation Spring Boot, Spring Data JPA et Spring Security : https://spring.io
- Mailpit : https://mailpit.axllent.org
- Documentation Mermaid : https://mermaid.js.org
- Directives pour déclarer l'utilisation de l'IA générative en génie logiciel :
  https://llm-guidelines.org/guidelines/declare-usage/
