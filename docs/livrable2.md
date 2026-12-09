# CAR-HMS — Livrable 2 : Domaine

> Sections 1 à 3, 6 et 7 : à compléter aux prochaines étapes.

## 4. Hypothèses et décisions de conception

Les hypothèses H1 à H32 du livrable 1 sont toujours valides. En faisant la conception tactique, nous avons
pris quelques décisions de plus qui ne viennent pas directement des exigences ou des contrats. Les voici.

**D1. Un seul type pour les niveaux.** Comme on a associé les deux échelles une à une (H1), nous utilisons
une seule énumération `Niveau` pour le niveau d'habileté, le niveau d'organisateur et la difficulté.
Elle est placée dans un petit paquetage `commun` parce que plusieurs sous-domaines l'utilisent.

**D2. L'inscription est un agrégat séparé.** Nous avons gardé les inscriptions dans leur propre agrégat,
séparé de la randonnée, pour respecter le découpage en sous-domaines du livrable 1.

**D3. Un service de domaine pour les places.** À cause de D2, la randonnée ne connaît pas ses inscriptions.
C'est donc un service de domaine, `ServiceInscription`, qui compte les inscriptions confirmées et qui calcule
la liste d'attente. Ensuite, le cas d'utilisation demande à la façade des randonnées de passer la randonnée
à complète ou ouverte.

**D4. La position dans la liste d'attente est calculée.** On ne garde pas la position dans l'inscription.
On trie plutôt les inscriptions « en attente » selon l'heure d'inscription. Comme ça, quand quelqu'un part,
les autres avancent tout seuls. Une réinscription a une nouvelle heure, donc elle va à la fin (H27).

**D5. Historique des statuts.** Chaque randonnée garde la liste de ses changements de statut (qui, quand,
quel statut, motif). Quand c'est le planificateur qui fait le changement, l'auteur est « Système » (H5).

**D6. Les administrateurs ont seulement un compte.** Un administrateur n'est pas un randonneur (H12). Nous avons
donc un `Compte` dans le sous-domaine Identité, avec un rôle RANDONNEUR ou ADMINISTRATEUR. Le mot de passe
est dans le compte et non dans le randonneur.

**D7. Organisateur n'est pas un rôle.** Un randonneur est organisateur s'il a une certification et un
niveau d'organisateur. Il le devient donc dès que l'administrateur lui donne une certification (UC 6.7).

**D8. Dates des saisons.** Les dates de l'été et de l'hiver (H19) sont gardées dans un objet
`ConfigurationSaisons` que l'administrateur peut modifier.

**D9. Courriels à renvoyer.** Chaque courriel est enregistré comme une `Notification`. Si l'envoi
échoue, elle est marquée « à renvoyer » pour qu'on réessaie plus tard (H20).

**D10. Pas d'agrégat pour la météo et les rapports.** La prévision vient du service externe et le rapport
est calculé à partir des randonnées. Rien n'est enregistré, donc ce sont seulement des objets-valeurs.

**D11. Chaque sous-domaine vérifie ses propres règles.** Pour créer une randonnée, par exemple, le
randonneur vérifie s'il peut diriger (adhésion, certification, niveau), le sentier vérifie s'il est permis
et ouvert à cette date, et la randonnée vérifie la date limite, la capacité et les conflits d'horaire.
C'est le cas d'utilisation qui appelle les façades l'une après l'autre.

**D12. Le sous-domaine Inscriptions lit les randonnées.** Pour vérifier une inscription, la façade des
inscriptions reçoit l'objet `Randonnee` (statut, date limite, horaire, organisateur). Elle le lit
seulement et ne le modifie jamais.

**D13. Copie complète des sentiers.** Nous gardons tous les sentiers de la CCN dans la copie locale, même
ceux où la randonnée n'est pas permise. On les filtre au moment de les proposer à l'organisateur. Comme
ça, le système peut dire clairement « la randonnée n'est pas permise sur ce sentier ».

**D14. Émetteur d'événements.** Les façades publient leurs événements avec l'interface `EmetteurEvenements`,
placée dans `application.services` comme les autres services techniques. Dans les tests, c'est un stub
qui garde la liste des événements reçus.

**D15. Les règles lancent une erreur.** Quand une règle n'est pas respectée, le domaine lance une
`RegleMetierException` avec un message qui explique la règle. Rien n'est sauvegardé dans ce cas.

## 5. Modèle du domaine

Dans les diagrammes :

- `<<racine>>` indique l'entité racine d'un agrégat, et `<<entité>>`, `<<objet-valeur>>` et `<<énumération>>` le type de chaque concept.
- Les liens à l'intérieur d'un agrégat sont des agrégations UML (losange vide).
- Quand un concept pointe vers un autre agrégat, on garde seulement son id (par exemple `sentierId`).
  La multiplicité de ces références est donnée sous chaque diagramme.

### 5.1 Planification des randonnées (cœur)

```mermaid
classDiagram
    class Randonnee {
        <<racine>>
        id : String
        titre : String
        description : String
        sentierId : String
        organisateurId : String
        debut : LocalDateTime
        dureeMinutes : Int
        dateLimite : LocalDateTime
        capacite : Int
        difficulte : Niveau
        statut : StatutRandonnee
        rappelEnvoye : Boolean
        accepteInscriptions(maintenant)
        chevauche(autre)
        fermer(maintenant)
        terminer(maintenant)
        annuler(auteur, motif, maintenant)
    }
    class ChangementStatut {
        <<objet-valeur>>
        statut : StatutRandonnee
        auteur : String
        date : LocalDateTime
        motif : String
    }
    class StatutRandonnee {
        <<énumération>>
        OUVERTE
        COMPLETE
        FERMEE
        TERMINEE
        ANNULEE
    }
    Randonnee "1" o-- "1..*" ChangementStatut : historique
    Randonnee --> StatutRandonnee
```

Références par id : une randonnée a **1** sentier (`sentierId`) et **1** organisateur (`organisateurId`).
La difficulté est copiée du sentier à la création (H25).

### 5.2 Inscriptions et liste d'attente (cœur)

```mermaid
classDiagram
    class Inscription {
        <<racine>>
        id : String
        randonneeId : String
        randonneurId : String
        statut : StatutInscription
        dateInscription : LocalDateTime
        estActive()
        confirmer()
        annuler(maintenant)
    }
    class StatutInscription {
        <<énumération>>
        CONFIRMEE
        EN_ATTENTE
        ANNULEE
    }
    Inscription --> StatutInscription
```

Références par id : une inscription concerne **1** randonnée et **1** randonneur. Une randonnée peut
avoir **0..\*** inscriptions et un randonneur aussi.

### 5.3 Membres (support)

```mermaid
classDiagram
    class Randonneur {
        <<racine>>
        id : String
        compteId : String
        courriel : String
        nom : String
        telephone : String
        adresse : String
        dateNaissance : LocalDate
        niveau : Niveau
        adhesion : StatutAdhesion
        niveauOrganisateur : Niveau
        estOrganisateur()
        verifierPeutSInscrire(difficulte)
        verifierPeutDiriger(difficulte, date)
    }
    class ContactUrgence {
        <<objet-valeur>>
        nom : String
        telephone : String
    }
    class Decharge {
        <<objet-valeur>>
        dateAcceptation : LocalDate
        nomTuteur : String
    }
    class Certification {
        <<objet-valeur>>
        numero : String
        dateDelivrance : LocalDate
        dateExpiration : LocalDate
    }
    class StatutAdhesion {
        <<énumération>>
        ACTIVE
        EXPIREE
        SUSPENDUE
    }
    class CodeInvitation {
        <<racine>>
        code : String
        utilise : Boolean
        randonneurId : String
        utiliser(randonneurId)
    }
    Randonneur "1" o-- "1" ContactUrgence
    Randonneur "1" o-- "1" Decharge
    Randonneur "1" o-- "0..1" Certification
    Randonneur --> StatutAdhesion
```

Références par id : un randonneur a **1** compte (`compteId`). Un code d'invitation est utilisé par
**0..1** randonneur (`randonneurId`).

### 5.4 Sentiers (support)

```mermaid
classDiagram
    class Sentier {
        <<racine>>
        id : String
        nom : String
        difficulte : Niveau
        saison : Saison
        randonneePermise : Boolean
        pointDepart()
    }
    class Coordonnee {
        <<objet-valeur>>
        latitude : Double
        longitude : Double
    }
    class Saison {
        <<énumération>>
        TOUTE_ANNEE
        ETE
        HIVER
    }
    class ConfigurationSaisons {
        <<racine>>
        estOuvert(saison, date)
    }
    class PeriodeSaison {
        <<objet-valeur>>
        saison : Saison
        debut : LocalDate
        fin : LocalDate
    }
    Sentier "1" o-- "1..*" Coordonnee : trace
    Sentier --> Saison
    ConfigurationSaisons "1" o-- "0..2" PeriodeSaison
```

Le point de départ est le premier point du tracé (H18).

### 5.5 Rapports d'utilisation (support)

```mermaid
classDiagram
    class RapportUtilisation {
        <<objet-valeur>>
        sentierId : String
        debut : LocalDate
        fin : LocalDate
        nbRandonnees : Int
        nbParticipants : Int
        nbAnnulees : Int
    }
```

Le rapport concerne **1** sentier (`sentierId`). Il n'est pas enregistré (D10).

### 5.6 Notifications (générique)

```mermaid
classDiagram
    class Notification {
        <<racine>>
        id : String
        destinataire : String
        sujet : String
        contenu : String
        statut : StatutEnvoi
        marquerEnvoyee()
        marquerARenvoyer()
    }
    class StatutEnvoi {
        <<énumération>>
        A_ENVOYER
        ENVOYEE
        A_RENVOYER
    }
    Notification --> StatutEnvoi
```

### 5.7 Identité et accès (générique)

```mermaid
classDiagram
    class Compte {
        <<racine>>
        id : String
        courriel : String
        motDePasse : String
        role : Role
        verifierMotDePasse(motDePasse)
    }
    class Role {
        <<énumération>>
        RANDONNEUR
        ADMINISTRATEUR
    }
    Compte --> Role
```

### 5.8 Météo (générique)

```mermaid
classDiagram
    class PrevisionMeteo {
        <<objet-valeur>>
        date : LocalDate
        pluie : Boolean
        neige : Boolean
    }
```

### 5.9 Type partagé

```mermaid
classDiagram
    class Niveau {
        <<énumération>>
        FACILE
        MODERE
        DIFFICILE
        TRES_DIFFICILE
    }
```

`FACILE` = débutant, `MODERE` = intermédiaire, `DIFFICILE` = avancé, `TRES_DIFFICILE` = expert (H1, D1).

### 5.10 Événements de domaine

Chaque changement d'état important émet un événement. Comme vu en cours, chaque événement contient l'heure
et l'id des objets concernés.

| Sous-domaine | Événement | Émis quand… |
|---|---|---|
| Randonnées | `RandonneeCreee` | une randonnée est créée |
| Randonnées | `StatutRandonneeChange` | le statut change (complète, ouverte, fermée, terminée) |
| Randonnées | `RandonneeAnnulee` | une randonnée est annulée |
| Randonnées | `RappelEnvoye` | le rappel est envoyé |
| Inscriptions | `InscriptionConfirmee` | une place est confirmée |
| Inscriptions | `InscriptionEnAttente` | le randonneur est mis en liste d'attente |
| Inscriptions | `InscriptionPromue` | le premier en attente obtient une place |
| Inscriptions | `InscriptionAnnulee` | une inscription est annulée |
| Membres | `RandonneurEnregistre` | un randonneur crée son compte |
| Membres | `RandonneurModifie` | le profil, le niveau, l'adhésion ou la certification change |
| Membres | `CodeInvitationUtilise` | un code d'invitation est utilisé |
