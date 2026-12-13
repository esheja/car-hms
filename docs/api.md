# API Web du CAR-HMS (livrable 3)

Toutes les adresses commencent par `http://localhost:8080` (ou par `/api` derrière nginx dans Docker).
Les données sont en JSON. Les dates sont au format ISO : `2026-12-20` ou `2026-12-20T09:00:00`.

## Connexion et session

La connexion crée une session côté serveur. Le navigateur garde un cookie `JSESSIONID`.
Dans Angular, il faut envoyer les requêtes avec `withCredentials: true`.

Réponses d'erreur :

| Code | Signification |
|---|---|
| 400 | Une règle du club n'est pas respectée. Corps : `{"message": "texte en français"}` à afficher tel quel |
| 401 | Pas connecté (ou mauvais mot de passe à la connexion) |
| 403 | Connecté, mais pas le droit (ex. un randonneur sur `/api/admin/...`) |

## Accès

| Qui | Adresses |
|---|---|
| Tout le monde | `POST /api/auth/login`, `POST /api/randonneurs`, `GET /api/randonnees`, `GET /api/randonnees/{id}` |
| Administrateur seulement | `/api/admin/...` |
| Utilisateur connecté | tout le reste |

## Authentification

### `POST /api/auth/login`
```json
{ "courriel": "org@cairn.ca", "motDePasse": "Org123!" }
```
Réponse 200 :
```json
{ "courriel": "org@cairn.ca", "role": "RANDONNEUR" }
```
`role` vaut `RANDONNEUR` ou `ADMINISTRATEUR`. Pour savoir si un randonneur est organisateur, utiliser `GET /api/moi/profil` (`organizer`).

### `POST /api/auth/logout`
Réponse 200, sans corps.

### `GET /api/auth/moi`
Même réponse que la connexion. 401 si personne n'est connecté (à appeler au démarrage d'Angular).

## Randonnées

### `GET /api/randonnees` (public)
Paramètres optionnels : `sentier` (nom), `date` (`2026-12-20`), `difficulte` (`facile`, `modéré`, `difficile`, `très difficile`), `pourMoi=true` (connecté seulement).
```json
[
  {
    "hikeId": "f422cd49-...",
    "title": "Sortie au Lauriault",
    "trailName": "Lauriault",
    "startDateTime": "2026-12-20T09:00:00",
    "difficulty": "facile",
    "organizerName": "Olivia Organisatrice",
    "remainingPlaces": 2,
    "waitlistOnly": false,
    "status": "ouverte"
  }
]
```
`waitlistOnly: true` veut dire que la randonnée est complète : afficher « liste d'attente ».

### `GET /api/randonnees/{id}` (public)
```json
{
  "hikeId": "f422cd49-...",
  "title": "Sortie au Lauriault",
  "description": "Boucle facile",
  "trailId": "ccn-lauriault",
  "trailName": "Lauriault",
  "startDateTime": "2026-12-20T09:00:00",
  "expectedDurationMinutes": 120,
  "registrationDeadline": "2026-12-18T18:00:00",
  "capacity": 2,
  "remainingPlaces": 2,
  "difficulty": "facile",
  "organizerName": "Olivia Organisatrice",
  "status": "ouverte"
}
```
400 si la randonnée n'est plus ouverte ni complète.

### `POST /api/randonnees` (organisateur)
```json
{
  "titre": "Sortie au Lauriault",
  "description": "Boucle facile",
  "sentierId": "ccn-lauriault",
  "debut": "2026-12-20T09:00:00",
  "dureeMinutes": 120,
  "dateLimite": "2026-12-18T18:00:00",
  "capacite": 10
}
```
Réponse 201 : `{ "id": "..." }`. 400 si une règle n'est pas respectée (certification, saison du sentier, date limite, conflit d'horaire...).

### `POST /api/randonnees/{id}/inscriptions` (connecté)
S'inscrire. Pas de corps. Réponse 204. L'inscription est confirmée ou mise en liste d'attente ; un courriel est envoyé.

### `POST /api/randonnees/{id}/annulation` (organisateur de la randonnée ou administrateur)
```json
{ "motif": "Mauvais temps" }
```
Réponse 204. Toutes les personnes inscrites reçoivent un courriel.

## Inscriptions

### `DELETE /api/inscriptions/{id}` (connecté)
Annuler sa propre inscription. `id` = `registrationId` de `GET /api/moi/inscriptions`. Réponse 204.

## Randonneurs

### `POST /api/randonneurs` (public)
S'enregistrer avec un code d'invitation.
```json
{
  "invitationCode": "INVITE-001",
  "email": "nouveau@cairn.ca",
  "password": "Nouveau123!",
  "fullName": "Nina Nouvelle",
  "phone": "613-555-0123",
  "address": "1 rue Principale, Gatineau",
  "birthDate": "2001-05-10",
  "emergencyContact": { "name": "Paul", "phone": "613-555-0456" },
  "skillLevel": "débutant",
  "waiverAccepted": true,
  "legalGuardianName": null
}
```
`skillLevel` : `débutant`, `intermédiaire`, `avancé`, `expert`. `legalGuardianName` est obligatoire si la personne a moins de 18 ans. Réponse 201.

## « Moi » (utilisateur connecté)

### `GET /api/moi/profil`
```json
{
  "email": "org@cairn.ca",
  "fullName": "Olivia Organisatrice",
  "phone": "613-555-0100",
  "address": "75 Laurier Ave E, Ottawa",
  "emergencyContactName": "Contact Urgence",
  "emergencyContactPhone": "613-555-0199",
  "skillLevel": "avancé",
  "membershipStatus": "active",
  "organizer": true,
  "organizerLevel": "très difficile",
  "certificationExpiry": "2028-12-31"
}
```
Pour un administrateur (qui n'est pas un randonneur), la réponse est 400.

### `PUT /api/moi/profil`
Tous les champs sont optionnels. Le niveau ne peut pas être changé ici (H24).
```json
{
  "nouveauCourriel": null,
  "nouveauMotDePasse": null,
  "telephone": "613-555-9999",
  "adresse": null,
  "contactUrgence": { "name": "Paul", "phone": "613-555-0456" }
}
```
Réponse 204. Si le courriel change, il faut se reconnecter avec le nouveau courriel.

### `GET /api/moi/inscriptions`
```json
[
  {
    "registrationId": "...",
    "hikeId": "...",
    "hikeTitle": "Sortie au Lauriault",
    "startDateTime": "2026-12-20T09:00:00",
    "status": "confirmée",
    "waitlistPosition": null,
    "hikeStatus": "ouverte"
  }
]
```
`status` : `confirmée` ou `en liste d'attente` (avec `waitlistPosition`).

### `GET /api/moi/randonnees` (organisateur)
Les randonnées dirigées par l'utilisateur connecté. Même format que `GET /api/randonnees`.

## Sentiers

### `GET /api/sentiers` (connecté)
Pour la liste déroulante de « Créer une randonnée ».
```json
[
  {
    "trailId": "ccn-lauriault",
    "name": "Lauriault",
    "difficulty": "facile",
    "season": "toute l'année",
    "startLatitude": 45.48,
    "startLongitude": -75.82
  }
]
```

## Administration (`ADMINISTRATEUR` seulement)

### `PUT /api/admin/randonneurs/{courriel}`
Tous les champs sont optionnels.
```json
{
  "adhesion": "suspendue",
  "niveau": "avancé",
  "certification": { "certificateNumber": "CERT-2026-002", "issueDate": "2026-01-01", "expiryDate": "2028-12-31" },
  "niveauOrganisateur": "difficile"
}
```
`adhesion` : `active`, `expirée`, `suspendue`. `niveauOrganisateur` est obligatoire avec `certification`. Réponse 204.

### `GET /api/admin/rapports?sentierId=ccn-lauriault&debut=2026-01-01&fin=2026-12-31`
```json
{
  "trailId": "ccn-lauriault",
  "trailName": "Lauriault",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31",
  "hikesHeld": 1,
  "participants": 1,
  "hikesCancelled": 0
}
```

### Planificateur et horloge de démonstration
| Adresse | Effet |
|---|---|
| `GET /api/admin/horloge` | `{"maintenant": "...", "decalageHeures": 0}` |
| `POST /api/admin/horloge/avancer?heures=48` | Avance l'heure de l'application |
| `POST /api/admin/horloge/reinitialiser` | Revient à l'heure réelle |
| `POST /api/admin/planificateur/executer` | Lance tout de suite Fermer / Rappel / Terminer. Réponse : `{"fermees": 1, "rappels": 1, "terminees": 0}` |
