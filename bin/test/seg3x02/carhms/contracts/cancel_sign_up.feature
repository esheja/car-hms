# language: fr
Fonctionnalité: Annuler une inscription
  Commande: cancelSignUp(CancelSignUpDto)
  Un randonneur se retire d'une randonnée avant la date limite d'inscription.

  Contexte:
    Soit une randonnée "H1" de capacité 2 avec la date limite d'inscription dans le futur
    Et "ana@example.com" et "bob@example.com" avec des inscriptions "confirmées" à "H1"
    Et "H1" a le statut "complète"

  Scénario: Annulation avec une personne en attente (H6)
    Soit "cleo@example.com" première en liste d'attente de "H1"
    Quand "ana@example.com" annule son inscription à "H1"
    Alors l'inscription d'"ana@example.com" a le statut "annulée"
    Et l'inscription de "cleo@example.com" a le statut "confirmée"
    Et "cleo@example.com" reçoit un courriel
    Et "H1" a le statut "complète"

  Scénario: La liste d'attente avance
    Soit "cleo@example.com" et "dan@example.com" en liste d'attente de "H1" dans cet ordre
    Quand "ana@example.com" annule son inscription à "H1"
    Alors "dan@example.com" devient première en liste d'attente

  Scénario: Annulation sans personne en attente rouvre la randonnée (H6)
    Quand "ana@example.com" annule son inscription à "H1"
    Alors "H1" a le statut "ouverte"
    Et le changement de statut est enregistré avec "ana@example.com" comme auteur

  Scénario: Annulation d'une inscription en liste d'attente
    Soit "cleo@example.com" et "dan@example.com" en liste d'attente de "H1" dans cet ordre
    Quand "cleo@example.com" annule son inscription à "H1"
    Alors l'inscription de "cleo@example.com" a le statut "annulée"
    Et "dan@example.com" avance en première position
    Et "ana@example.com" et "bob@example.com" restent "confirmées"
    Et "H1" a le statut "complète"

  Scénario: Date limite passée
    Soit la date limite d'inscription de "H1" passée
    Quand "ana@example.com" annule son inscription à "H1"
    Alors l'annulation est refusée
    Et l'inscription reste "confirmée"

  Scénario: Randonnée fermée
    Soit "H1" avec le statut "fermée"
    Quand "ana@example.com" annule son inscription à "H1"
    Alors l'annulation est refusée

  Scénario: Annuler l'inscription d'un autre randonneur
    Quand "eli@example.com" annule l'inscription d'"ana@example.com" à "H1"
    Alors l'annulation est refusée

  Scénario: Inscription déjà annulée
    Soit l'inscription d'"ana@example.com" déjà "annulée"
    Quand "ana@example.com" annule de nouveau cette inscription
    Alors l'annulation est refusée
