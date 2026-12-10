<div align="center">

## 1. Page couverture

# [Groupe 7]

## Système de gestion des événements de randonnée du Cairn
## CAR-HMS

### Livrable 2 : Domaine

**Cours :** SEG3502
**Professeur :** Kalonji Kalala
**Date :** 9 décembre 2026

| Membre de l'équipe | Numéro d'étudiant | Utilisateur GitHub |
|---|---|---|
| Marieva Ingabire | 300376249 | linga54 |
| Elssy Sheja | 300364336 | esheja |

Dépôt : https://github.com/esheja/car-hms

</div>

---

## 2. Sommaire exécutif

Ce document est notre deuxième livrable pour le projet CAR-HMS. Dans le livrable 1, nous avions analysé
le domaine. Ici, nous faisons la conception tactique du domaine et nous la codons en Kotlin. Le document
s'adresse au professeur et aux assistants du cours, et il sert aussi de référence à notre équipe pour le
livrable 3.

En résumé, nous présentons d'abord les décisions de conception que nous avons prises, puis un diagramme
de classes pour chaque sous-domaine. Ensuite, nous montrons avec des diagrammes de séquence comment
chaque cas d'utilisation est réalisé avec les façades, les fabriques, les dépôts et les événements de
domaine. Les 109 scénarios de nos contrats Cucumber s'exécutent tous avec succès (`./gradlew test`).

## 3. Description de l'équipe et des rôles

Le travail a été réparti également entre les deux membres. Chaque partie a été relue par l'autre membre
avant d'être poussée sur GitHub.

| Membre | Tâches réalisées | % du travail |
|---|---|---|
| Marieva | Domaine : randonnées, inscriptions, rapport et types communs | 50 % |
| Marieva | Services externes, cas d'utilisation vides, stubs et définitions d'étapes (créer, parcourir, s'inscrire, annuler une inscription, fermer) | 50 % |
| Marieva | Réalisations et diagrammes de séquence 6.0 à 6.5, code des cas d'utilisation correspondants | 50 % |
| Elssy | Domaine : membres, sentiers, notifications, identité et météo, diagrammes de classes | 50 % |
| Elssy | Définitions d'étapes (s'enregistrer, profil, administration, annuler une randonnée, rappel), workflow GitHub Actions | 50 % |
| Elssy | Réalisations et diagrammes de séquence 6.6 à 6.9, code des cas d'utilisation correspondants | 50 % |
| Marieva & Elssy | Hypothèses et décisions, relecture du document, tests dans IntelliJ | 50 % / 50 % |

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

**D16. Une classe d'aide pour les courriels.** Plusieurs cas d'utilisation envoient des courriels. Pour ne
pas répéter le même code, ils utilisent tous la classe `EnvoiCourriel` (couche application). Elle enregistre
la notification, appelle le service de courriel et marque la notification « à renvoyer » si l'envoi échoue (H20).

**D17. La façade des membres vérifie les droits.** Les règles « peut s'inscrire » et « peut diriger » sont
dans l'entité `Randonneur`. Les cas d'utilisation n'appellent pas l'entité directement : ils passent par la
façade (`verifierPeutSInscrire`, `peutSInscrire`, `verifierPeutDiriger`).

**D18. Le rappel est ignoré s'il n'est pas dû.** La méthode `Randonnee.doitRecevoirRappel` vérifie que la
randonnée est fermée, pas encore rappelée, et commence dans 24 heures ou moins (H21, H31). Sinon, le
planificateur ne fait rien : ce n'est pas une erreur, donc aucune exception n'est lancée.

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

## 6. Réalisations de cas d'utilisation

Pour chaque cas d'utilisation, nous avons fait deux niveaux de diagrammes de séquence :

- **Niveau 1** : l'acteur appelle le cas d'utilisation (couche application). Celui-ci collabore avec les
  **façades** des sous-domaines et les **services externes** (horloge, courriel, météo, CCN).
- **Niveau 2** : ce qui se passe **dans la façade** : la **fabrique** crée l'entité, le **dépôt** la retrouve
  et la sauvegarde, l'**entité** applique la règle, et l'**émetteur** publie un **événement de domaine** pour
  chaque changement d'état.

Les diagrammes montrent le scénario principal. Quand une règle n'est pas respectée, la façade ou
l'entité lance une `RegleMetierException` et rien n'est sauvegardé (D15). Les règles vérifiées à chaque
étape sont expliquées dans les sections 4 et 5 et dans les commentaires du code.
Les noms des classes sont ceux du code (`application.usecases.implementation`).

### 6.0 Envoi d'un courriel (utilisé par plusieurs cas d'utilisation)

Plusieurs cas d'utilisation envoient des courriels. Ils passent tous par la petite classe `EnvoiCourriel`
(D16). Dans les autres diagrammes, on écrit seulement `envoyer(...)`.

```mermaid
sequenceDiagram
    participant UC as Cas d'utilisation
    participant EC as EnvoiCourriel
    participant NF as NotificationFacade
    participant F as NotificationFactory
    participant D as NotificationRepository
    participant SC as ServiceCourriel
    UC->>EC: envoyer(destinataire, sujet, contenu)
    EC->>NF: creerNotification(destinataire, sujet, contenu)
    NF->>F: creerNotification(...)
    F-->>NF: notification (A_ENVOYER)
    NF->>D: sauvegarder(notification)
    EC->>SC: envoyer(destinataire, sujet, contenu)
    alt le service répond
        EC->>NF: marquerEnvoyee(id)
    else service indisponible
        EC->>NF: marquerARenvoyer(id)
    end
    NF->>D: sauvegarder(notification)
```

### 6.1 Créer une randonnée (`CreateHikeImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor O as Organisateur
    participant UC as CreateHikeImpl
    participant H as Horloge
    participant CCN as ServiceCcn
    participant SF as SentierFacade
    participant MF as MembreFacade
    participant RF as RandonneeFacade
    O->>UC: createHike(CreateHikeDto)
    UC->>H: maintenant()
    UC->>CCN: recupererSentiers()
    alt la CCN répond
        UC->>SF: synchroniser(donnees)
    else CCN indisponible
        UC->>UC: utiliser la copie locale
    end
    UC->>SF: verifierDisponible(trailId, date)
    SF-->>UC: sentier
    UC->>MF: trouverParCourriel(organizerEmail)
    MF-->>UC: organisateur
    UC->>MF: verifierPeutDiriger(organisateur.id, sentier.difficulte, date)
    UC->>RF: creerRandonnee(infos, sentier.difficulte, auteur, maintenant)
    RF-->>UC: id de la randonnée
    UC-->>O: id
```

**Niveau 2** : `RandonneeFacadeImpl.creerRandonnee`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant F as RandonneeFactory
    participant D as RandonneeRepository
    participant R as Randonnee
    participant E as EmetteurEvenements
    RF->>RF: verifier titre, capacite, duree, date limite
    RF->>F: creerRandonnee(infos, difficulte)
    F-->>RF: randonnee (OUVERTE)
    RF->>D: trouverParOrganisateur(organisateurId)
    D-->>RF: autres randonnées
    loop chaque autre randonnée non annulée
        RF->>R: chevauche(autre)
    end
    RF->>R: enregistrerCreation(auteur, maintenant)
    RF->>D: sauvegarder(randonnee)
    RF->>E: emettre(RandonneeCreee)
```

### 6.2 Parcourir les randonnées (`BrowseHikesImpl`)

Ce cas d'utilisation ne fait que lire : il ne change aucun état, donc il n'émet aucun événement.

**Niveau 1**

```mermaid
sequenceDiagram
    actor V as Visiteur ou randonneur
    participant UC as BrowseHikesImpl
    participant RF as RandonneeFacade
    participant SF as SentierFacade
    participant MF as MembreFacade
    participant IF as InscriptionFacade
    V->>UC: browseHikes(BrowseHikesQueryDto)
    UC->>RF: randonneesVisibles()
    RF-->>UC: randonnees
    opt filtre par sentier
        UC->>SF: trouverSentier(sentierId)
    end
    UC->>UC: filtrer par date et difficulte
    opt filtre Pour moi
        UC->>MF: trouverParCourriel(requesterEmail)
        loop chaque randonnée
            UC->>MF: peutSInscrire(randonneurId, difficulte)
        end
    end
    loop chaque randonnée gardée
        UC->>SF: trouverSentier(sentierId)
        UC->>MF: trouverRandonneur(organisateurId)
        UC->>IF: placesRestantes(randonnee)
    end
    UC-->>V: List<HikeSummaryDto>
```

**Niveau 2** : `RandonneeFacadeImpl.randonneesVisibles` et `InscriptionFacadeImpl.placesRestantes`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    participant IF as InscriptionFacadeImpl
    participant S as ServiceInscription
    participant DI as InscriptionRepository
    RF->>DR: trouverToutes()
    DR-->>RF: randonnées
    RF->>RF: garder ouvertes et completes, trier
    IF->>S: placesRestantes(randonnee)
    S->>DI: trouverParRandonnee(randonneeId)
    DI-->>S: inscriptions
    S-->>IF: places restantes
```

### 6.3 S'inscrire à une randonnée (`SignUpForHikeImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor Ra as Randonneur
    participant UC as SignUpForHikeImpl
    participant H as Horloge
    participant MF as MembreFacade
    participant RF as RandonneeFacade
    participant IF as InscriptionFacade
    participant EC as EnvoiCourriel
    Ra->>UC: signUpForHike(SignUpForHikeDto)
    UC->>H: maintenant()
    UC->>MF: trouverParCourriel(hikerEmail)
    UC->>RF: trouverRandonnee(hikeId)
    UC->>MF: verifierPeutSInscrire(randonneurId, difficulte)
    UC->>IF: randonneesActives(randonneurId)
    loop chaque id
        UC->>RF: trouverRandonnee(id)
    end
    UC->>IF: inscrire(randonneurId, randonnee, autres, maintenant)
    IF-->>UC: inscription
    alt inscription confirmée
        UC->>IF: placesRestantes(randonnee)
        opt plus aucune place
            UC->>RF: marquerComplete(randonneeId, auteur, maintenant)
        end
        UC->>EC: envoyer(courriel, "Inscription confirmée", ...)
    else en liste d'attente
        UC->>IF: position(inscription)
        UC->>EC: envoyer(courriel, "Liste d'attente", ... position ...)
    end
```

**Niveau 2** : `InscriptionFacadeImpl.inscrire` et `RandonneeFacadeImpl.marquerComplete`

```mermaid
sequenceDiagram
    participant IF as InscriptionFacadeImpl
    participant R as Randonnee
    participant DI as InscriptionRepository
    participant S as ServiceInscription
    participant FI as InscriptionFactory
    participant E as EmetteurEvenements
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    IF->>R: accepteInscriptions(maintenant)
    IF->>DI: trouverParRandonnee(randonneeId)
    loop chaque autre randonnée
        IF->>R: chevauche(autre)
    end
    IF->>S: placesRestantes(randonnee)
    IF->>FI: creerInscription(randonneeId, randonneurId, statut, maintenant)
    FI-->>IF: inscription
    IF->>DI: sauvegarder(inscription)
    alt CONFIRMEE
        IF->>E: emettre(InscriptionConfirmee)
    else EN_ATTENTE
        IF->>S: position(inscription)
        IF->>E: emettre(InscriptionEnAttente)
    end
    RF->>DR: trouver(randonneeId)
    RF->>R: marquerComplete(auteur, maintenant)
    RF->>DR: sauvegarder(randonnee)
    RF->>E: emettre(StatutRandonneeChange)
```

### 6.4 Annuler une inscription (`CancelSignUpImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor Ra as Randonneur
    participant UC as CancelSignUpImpl
    participant H as Horloge
    participant MF as MembreFacade
    participant IF as InscriptionFacade
    participant RF as RandonneeFacade
    participant EC as EnvoiCourriel
    Ra->>UC: cancelSignUp(CancelSignUpDto)
    UC->>H: maintenant()
    UC->>MF: trouverParCourriel(hikerEmail)
    UC->>IF: trouverInscription(registrationId)
    UC->>RF: trouverRandonnee(randonneeId)
    UC->>IF: annulerInscription(inscriptionId, randonneurId, randonnee, maintenant)
    IF-->>UC: inscription promue ou rien
    UC->>EC: envoyer(courriel, "Inscription annulée", ...)
    alt une inscription est promue
        UC->>MF: trouverRandonneur(promue.randonneurId)
        UC->>EC: envoyer(courriel du promu, "Place confirmée", ...)
    else personne en attente et la randonnée était complète
        UC->>IF: placesRestantes(randonnee)
        UC->>RF: rouvrir(randonneeId, auteur, maintenant)
    end
```

**Niveau 2** : `InscriptionFacadeImpl.annulerInscription`

```mermaid
sequenceDiagram
    participant IF as InscriptionFacadeImpl
    participant DI as InscriptionRepository
    participant R as Randonnee
    participant I as Inscription
    participant S as ServiceInscription
    participant P as Premier en attente
    participant E as EmetteurEvenements
    IF->>DI: trouver(inscriptionId)
    IF->>R: accepteInscriptions(maintenant)
    IF->>I: annuler(maintenant)
    IF->>DI: sauvegarder(inscription)
    IF->>E: emettre(InscriptionAnnulee)
    opt l'inscription était confirmée
        IF->>S: listeAttente(randonneeId)
        S-->>IF: liste d'attente
        opt la liste n'est pas vide
            IF->>P: confirmer()
            IF->>DI: sauvegarder(premier)
            IF->>E: emettre(InscriptionPromue)
        end
    end
```

Pour `rouvrir`, la façade des randonnées suit le même schéma que `marquerComplete` (section 6.3) :
`trouver`, `Randonnee.rouvrir`, `sauvegarder`, puis `emettre(StatutRandonneeChange)`.

### 6.5 Fermer et terminer une randonnée (`CloseHikeImpl`)

**Niveau 1** : fermeture à la date limite (`closeHike`)

```mermaid
sequenceDiagram
    actor P as Planificateur
    participant UC as CloseHikeImpl
    participant H as Horloge
    participant RF as RandonneeFacade
    participant IF as InscriptionFacade
    participant MF as MembreFacade
    participant EC as EnvoiCourriel
    P->>UC: closeHike(CloseHikeDto)
    UC->>H: maintenant()
    UC->>RF: fermerRandonnee(hikeId, maintenant)
    UC->>RF: trouverRandonnee(hikeId)
    UC->>IF: annulerListeAttente(hikeId, maintenant)
    IF-->>UC: inscriptions annulees
    loop chaque inscription annulée
        UC->>MF: trouverRandonneur(randonneurId)
        UC->>EC: envoyer(courriel, "Liste d'attente annulée", ...)
    end
```

**Niveau 2** : `RandonneeFacadeImpl.fermerRandonnee` et `InscriptionFacadeImpl.annulerListeAttente`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    participant R as Randonnee
    participant IF as InscriptionFacadeImpl
    participant DI as InscriptionRepository
    participant I as Inscription
    participant E as EmetteurEvenements
    RF->>DR: trouver(hikeId)
    RF->>R: fermer(maintenant)
    RF->>DR: sauvegarder(randonnee)
    RF->>E: emettre(StatutRandonneeChange)
    IF->>DI: trouverParRandonnee(hikeId)
    loop chaque inscription EN_ATTENTE
        IF->>I: annuler(maintenant)
        IF->>DI: sauvegarder(inscription)
        IF->>E: emettre(InscriptionAnnulee)
    end
```

**Niveau 1** : randonnée passée (`completeHike`)

```mermaid
sequenceDiagram
    actor P as Planificateur
    participant UC as CloseHikeImpl
    participant H as Horloge
    participant RF as RandonneeFacade
    P->>UC: completeHike(CompleteHikeDto)
    UC->>H: maintenant()
    UC->>RF: terminerRandonnee(hikeId, maintenant)
```

**Niveau 2** : `RandonneeFacadeImpl.terminerRandonnee`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    participant R as Randonnee
    participant E as EmetteurEvenements
    RF->>DR: trouver(hikeId)
    RF->>R: terminer(maintenant)
    RF->>DR: sauvegarder(randonnee)
    RF->>E: emettre(StatutRandonneeChange)
```

### 6.6 S'enregistrer (`RegisterHikerImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor V as Visiteur
    participant UC as RegisterHikerImpl
    participant H as Horloge
    participant MF as MembreFacade
    participant IdF as IdentiteFacade
    V->>UC: registerHiker(RegisterHikerDto)
    UC->>H: maintenant()
    UC->>MF: verifierEnregistrement(infos, maintenant)
    UC->>IdF: creerCompte(courriel, motDePasse, RANDONNEUR)
    IdF-->>UC: compteId
    UC->>MF: enregistrerRandonneur(infos, compteId, maintenant)
    MF-->>UC: id du randonneur
```

**Niveau 2** : `MembreFacadeImpl.enregistrerRandonneur` et `IdentiteFacadeImpl.creerCompte`

```mermaid
sequenceDiagram
    participant IdF as IdentiteFacadeImpl
    participant DC as CompteRepository
    participant FC as CompteFactory
    participant MF as MembreFacadeImpl
    participant DCode as CodeInvitationRepository
    participant DR as RandonneurRepository
    participant FR as RandonneurFactory
    participant C as CodeInvitation
    participant E as EmetteurEvenements
    IdF->>DC: trouverParCourriel(courriel)
    IdF->>FC: creerCompte(courriel, motDePasse, role)
    FC-->>IdF: compte (mot de passe haché)
    IdF->>DC: sauvegarder(compte)
    MF->>DCode: trouver(code)
    MF->>DR: trouverParCourriel(courriel)
    MF->>MF: verifierEnregistrement(infos)
    MF->>FR: creerRandonneur(infos, compteId, aujourdHui)
    FR-->>MF: randonneur (adhésion ACTIVE)
    MF->>DR: sauvegarder(randonneur)
    MF->>C: utiliser(randonneurId)
    MF->>DCode: sauvegarder(code)
    MF->>E: emettre(RandonneurEnregistre)
    MF->>E: emettre(CodeInvitationUtilise)
```

### 6.7 Mettre à jour un randonneur (`UpdateHikerImpl`)

**Niveau 1** : par le randonneur lui-même (`updateOwnProfile`)

```mermaid
sequenceDiagram
    actor Ra as Randonneur
    participant UC as UpdateHikerImpl
    participant H as Horloge
    participant MF as MembreFacade
    participant IdF as IdentiteFacade
    Ra->>UC: updateOwnProfile(UpdateOwnProfileDto)
    UC->>H: maintenant()
    UC->>UC: verifier que c'est son propre profil
    UC->>MF: trouverParCourriel(hikerEmail)
    UC->>MF: modifierProfil(randonneurId, modif, maintenant)
    opt nouveau courriel
        UC->>IdF: changerCourriel(compteId, nouveau)
    end
    opt nouveau mot de passe
        UC->>IdF: changerMotDePasse(compteId, nouveau)
    end
```

**Niveau 2** : `MembreFacadeImpl.modifierProfil`

```mermaid
sequenceDiagram
    participant MF as MembreFacadeImpl
    participant DR as RandonneurRepository
    participant R as Randonneur
    participant E as EmetteurEvenements
    MF->>DR: trouver(randonneurId)
    MF->>MF: verifierTelephone(telephone)
    opt nouveau courriel
        MF->>DR: trouverParCourriel(nouveau)
    end
    MF->>R: modifierProfil(modif)
    MF->>DR: sauvegarder(randonneur)
    MF->>E: emettre(RandonneurModifie)
```

**Niveau 1** : par un administrateur (`updateHikerAsAdmin`)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant UC as UpdateHikerImpl
    participant H as Horloge
    participant IdF as IdentiteFacade
    participant MF as MembreFacade
    participant C as Certification
    A->>UC: updateHikerAsAdmin(UpdateHikerAsAdminDto)
    UC->>H: maintenant()
    UC->>IdF: estAdministrateur(adminEmail)
    UC->>MF: trouverParCourriel(hikerEmail)
    opt certification donnée
        UC->>C: Certification(numero, delivrance, expiration)
    end
    UC->>MF: modifierParAdministrateur(id, adhesion, niveau, certification, niveauOrganisateur, maintenant)
```

**Niveau 2** : `MembreFacadeImpl.modifierParAdministrateur`

```mermaid
sequenceDiagram
    participant MF as MembreFacadeImpl
    participant DR as RandonneurRepository
    participant R as Randonneur
    participant E as EmetteurEvenements
    MF->>DR: trouver(randonneurId)
    opt adhésion donnée
        MF->>R: changerAdhesion(statut)
    end
    opt niveau donné
        MF->>R: changerNiveau(niveau)
    end
    opt certification donnée
        MF->>R: certifier(certification, niveauOrganisateur)
    end
    MF->>DR: sauvegarder(randonneur)
    MF->>E: emettre(RandonneurModifie)
```

### 6.8 Annuler une randonnée (`CancelHikeImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor O as Organisateur ou administrateur
    participant UC as CancelHikeImpl
    participant H as Horloge
    participant IdF as IdentiteFacade
    participant MF as MembreFacade
    participant RF as RandonneeFacade
    participant IF as InscriptionFacade
    participant EC as EnvoiCourriel
    O->>UC: cancelHike(CancelHikeDto)
    UC->>H: maintenant()
    UC->>IdF: estAdministrateur(actorEmail)
    opt pas administrateur
        UC->>MF: trouverParCourriel(actorEmail)
    end
    UC->>RF: annulerRandonnee(hikeId, acteurId, estAdmin, auteur, motif, maintenant)
    UC->>RF: trouverRandonnee(hikeId)
    UC->>IF: annulerToutes(hikeId, maintenant)
    IF-->>UC: inscriptions annulées
    loop chaque inscription annulée
        UC->>MF: trouverRandonneur(randonneurId)
        UC->>EC: envoyer(courriel, "Randonnée annulée", ... motif ...)
    end
```

**Niveau 2** : `RandonneeFacadeImpl.annulerRandonnee` et `InscriptionFacadeImpl.annulerToutes`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    participant R as Randonnee
    participant IF as InscriptionFacadeImpl
    participant DI as InscriptionRepository
    participant I as Inscription
    participant E as EmetteurEvenements
    RF->>DR: trouver(hikeId)
    RF->>RF: verifier organisateur ou administrateur
    RF->>R: annuler(auteur, motif, maintenant)
    RF->>DR: sauvegarder(randonnee)
    RF->>E: emettre(RandonneeAnnulee)
    IF->>DI: trouverParRandonnee(hikeId)
    loop chaque inscription active
        IF->>I: annuler(maintenant)
        IF->>DI: sauvegarder(inscription)
        IF->>E: emettre(InscriptionAnnulee)
    end
```

### 6.9 Envoyer le rappel (`SendHikeReminderImpl`)

**Niveau 1**

```mermaid
sequenceDiagram
    actor P as Planificateur
    participant UC as SendHikeReminderImpl
    participant H as Horloge
    participant RF as RandonneeFacade
    participant R as Randonnee
    participant SF as SentierFacade
    participant SM as ServiceMeteo
    participant MeF as MeteoFacade
    participant IF as InscriptionFacade
    participant MF as MembreFacade
    participant EC as EnvoiCourriel
    P->>UC: sendHikeReminder(SendHikeReminderDto)
    UC->>H: maintenant()
    UC->>RF: trouverRandonnee(hikeId)
    UC->>R: doitRecevoirRappel(maintenant)
    UC->>SF: trouverSentier(sentierId)
    UC->>SM: prevision(pointDepart, date)
    alt le service météo répond
        SM-->>UC: prévision
    else indisponible
        UC->>UC: continuer sans prevision
    end
    UC->>MeF: avertissement(prevision)
    UC->>IF: inscriptionsConfirmees(randonneeId)
    loop chaque participant confirmé
        UC->>MF: trouverRandonneur(randonneurId)
        UC->>EC: envoyer(courriel, "Rappel de randonnée", date, heure, sentier, point de départ, avertissement)
    end
    UC->>RF: marquerRappelEnvoye(randonneeId, avecAvertissement, maintenant)
```

**Niveau 2** : `RandonneeFacadeImpl.marquerRappelEnvoye`

```mermaid
sequenceDiagram
    participant RF as RandonneeFacadeImpl
    participant DR as RandonneeRepository
    participant R as Randonnee
    participant E as EmetteurEvenements
    RF->>DR: trouver(randonneeId)
    RF->>R: marquerRappelEnvoye()
    RF->>DR: sauvegarder(randonnee)
    RF->>E: emettre(RappelEnvoye)
```

## 7. Références

- K. Kalala, *Système de gestion des événements de randonnée du Cairn (CAR-HMS) – Document des exigences
  initiales*, CAR-Req-01, Université d'Ottawa, 2026.
- K. Kalala, *SEG 3502 – Projet de l'automne 2026, Livrable 2 : Domaine*, Université d'Ottawa, 2026.
- Groupe 7, *CAR-HMS – Livrable 1*, Université d'Ottawa, 2026.
- Notes de cours de SEG 3502 : *Conception pilotée par le domaine* et *Architecture logicielle*,
  Université d'Ottawa, 2026.
- Documentation Mermaid (diagrammes de classes et de séquence) : https://mermaid.js.org
- Documentation Cucumber JVM : https://cucumber.io/docs/cucumber/

## Annexe A – Bonus : développement piloté par les tests et intégration continue

Nous avons ajouté le workflow `.github/workflows/contrats.yml`. Il se lance seulement à la main
(onglet Actions, `workflow_dispatch`), compile le projet et exécute les contrats avec `./gradlew test`.
Il a une limite de temps de 15 minutes pour le travail et de 10 minutes pour l'étape des tests.

Le workflow a été ajouté avant l'implémentation des cas d'utilisation. À ce moment, les définitions
d'étapes et les stubs compilaient, mais les cas d'utilisation étaient vides (`TODO`).

- Première exécution, les contrats échouent (108 échecs sur 109 ; le seul qui passe appelle directement
  le domaine pour le rapport, qui n'a pas de cas d'utilisation) :
  https://github.com/esheja/car-hms/actions/runs/48425011626
- Exécution où tous les tests réussissent (109 sur 109) :
  https://github.com/esheja/car-hms/actions/runs/48468681995/job/148887119384
