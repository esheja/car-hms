# language: fr
Fonctionnalité: Fermer une randonnée
  Commande: closeHike(CloseHikeDto)
  Action automatique du planificateur interne, auteur « Système » (H5).

  Contexte:
    Soit une randonnée "H1" avec une date limite d'inscription arrivée

  Plan du scénario: Fermeture à la date limite
    Soit "H1" avec le statut "<statut>"
    Quand le planificateur ferme "H1"
    Alors "H1" a le statut "fermée"
    Et le changement de statut est enregistré avec "Système" comme auteur

    Exemples:
      | statut   |
      | ouverte  |
      | complète |

  Scénario: Les inscriptions en attente sont annulées à la fermeture (H26, annexe A.4)
    Soit "H1" avec le statut "complète" et "cleo@example.com" et "dan@example.com" en liste d'attente
    Quand le planificateur ferme "H1"
    Alors les inscriptions de "cleo@example.com" et "dan@example.com" ont le statut "annulée"
    Et chacun reçoit un courriel d'avertissement

  Scénario: Les inscriptions confirmées sont conservées
    Soit "H1" avec le statut "complète" et "ana@example.com" confirmée
    Quand le planificateur ferme "H1"
    Alors l'inscription d'"ana@example.com" reste "confirmée"

  Scénario: Plus aucune inscription ni annulation après la fermeture
    Soit "H1" fermée par le planificateur
    Quand "ana@example.com" tente de s'inscrire à "H1"
    Alors l'inscription est refusée
    Et l'annulation d'une inscription confirmée est aussi refusée

  Scénario: La date limite n'est pas encore arrivée
    Soit une randonnée "H2" avec une date limite dans le futur
    Quand le planificateur tente de fermer "H2"
    Alors "H2" garde son statut

  Scénario: Randonnée annulée
    Soit "H1" avec le statut "annulée"
    Quand le planificateur tente de fermer "H1"
    Alors "H1" garde le statut "annulée"

  Scénario: Le courriel d'avertissement échoue (H20)
    Soit "cleo@example.com" en liste d'attente de "H1" et le service de courriel indisponible
    Quand le planificateur ferme "H1"
    Alors "H1" est fermée et l'inscription de "cleo@example.com" est "annulée"
    Et l'envoi du courriel est réessayé plus tard
