# language: fr
Fonctionnalité: Annuler une randonnée
  Commande: cancelHike(CancelHikeDto)
  Un organisateur annule ses propres randonnées ; un administrateur peut annuler n'importe laquelle (H10).

  Contexte:
    Soit un organisateur "oli@cairn.ca" et un administrateur "admin@cairn.ca"
    Et une randonnée "H1" créée par "oli@cairn.ca", qui n'a pas commencé
    Et "ana@example.com" avec une inscription "confirmée" à "H1"
    Et "cleo@example.com" avec une inscription "en liste d'attente" à "H1"

  Scénario: L'organisateur annule sa propre randonnée
    Quand "oli@cairn.ca" annule "H1" avec le motif "Orage violent prévu"
    Alors "H1" a le statut "annulée"
    Et l'auteur "oli@cairn.ca" et le motif "Orage violent prévu" sont enregistrés
    Et les inscriptions d'"ana@example.com" et de "cleo@example.com" sont "annulées"
    Et chacune reçoit un courriel contenant le motif

  Scénario: L'administrateur annule n'importe quelle randonnée
    Quand "admin@cairn.ca" annule "H1" avec le motif "Fermeture du parc"
    Alors "H1" a le statut "annulée"
    Et l'auteur "admin@cairn.ca" est enregistré

  Scénario: Un organisateur ne peut pas annuler la randonnée d'un autre (H10)
    Soit un autre organisateur "max@cairn.ca"
    Quand "max@cairn.ca" annule "H1" avec le motif "Test"
    Alors l'annulation est refusée
    Et "H1" garde son statut

  Plan du scénario: Annulation d'une randonnée fermée ou complète
    Soit "H1" avec le statut "<statut>"
    Quand "oli@cairn.ca" annule "H1" avec le motif "Imprévu"
    Alors "H1" a le statut "annulée"

    Exemples:
      | statut   |
      | ouverte  |
      | complète |
      | fermée   |

  Scénario: Motif vide
    Quand "oli@cairn.ca" annule "H1" avec un motif vide
    Alors l'annulation est refusée
    Et "H1" garde son statut

  Scénario: Randonnée déjà annulée
    Soit "H1" avec le statut "annulée"
    Quand "oli@cairn.ca" annule "H1" avec le motif "Imprévu"
    Alors l'annulation est refusée

  Scénario: Randonnée déjà commencée
    Soit "H1" qui a déjà commencé
    Quand "oli@cairn.ca" annule "H1" avec le motif "Imprévu"
    Alors l'annulation est refusée

  Scénario: Un randonneur ne peut pas annuler une randonnée
    Quand "ana@example.com" annule "H1" avec le motif "Imprévu"
    Alors l'annulation est refusée

  Scénario: Le courriel échoue pour un participant (H20)
    Soit le service de courriel indisponible
    Quand "oli@cairn.ca" annule "H1" avec le motif "Imprévu"
    Alors "H1" et toutes ses inscriptions sont "annulées"
    Et l'envoi des courriels est réessayé plus tard
